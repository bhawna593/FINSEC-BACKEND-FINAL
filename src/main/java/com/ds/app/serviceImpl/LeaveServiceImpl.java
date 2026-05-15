package com.ds.app.serviceImpl;

import com.ds.app.dto.request.LeaveActionRequestDTO;
import com.ds.app.dto.request.LeaveApplyRequestDTO;
import com.ds.app.dto.request.LeaveTypeRequestDTO;
import com.ds.app.dto.response.LeaveBalanceSummaryDTO;
import com.ds.app.dto.response.LeaveRequestResponseDTO;
import com.ds.app.dto.response.LeaveTypeResponseDTO;
import com.ds.app.entity.AppUser;
import com.ds.app.entity.Employee;
import com.ds.app.entity.EmployeeLeaveBalance;
import com.ds.app.entity.LeaveRequest;
import com.ds.app.entity.LeaveType;
import com.ds.app.entity.UserRole;
import com.ds.app.enums.LeaveStatus;
import com.ds.app.exception.HrException;
import com.ds.app.repository.AppUserRepository;
import com.ds.app.repository.EmployeeLeaveBalanceRepository;
import com.ds.app.repository.LeaveRequestRepository;
import com.ds.app.repository.LeaveTypeRepository;
import com.ds.app.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class LeaveServiceImpl {

	@Autowired
	private LeaveTypeRepository leaveTypeRepo;
	@Autowired
	private EmployeeLeaveBalanceRepository balanceRepo;
	@Autowired
	private LeaveRequestRepository leaveRequestRepo;
	@Autowired
	private EmployeeRepository employeeRepo;
	
	@Autowired
	private AppUserRepository appUserRepo;
	

	// HR creates a new leave type
	// Also auto-creates EmployeeLeaveBalance for every existing employee
	@Transactional
	public LeaveTypeResponseDTO createLeaveType(LeaveTypeRequestDTO req) {

		// prevent duplicate name
		if (leaveTypeRepo.existsByName(req.getName()))
			throw new HrException("Leave type '" + req.getName() + "' already exists");

		LeaveType lt = new LeaveType();
		lt.setName(req.getName());
		lt.setYearlyQuota(req.getYearlyQuota());
		lt.setUnpaid(req.getUnpaid());
		lt.setValidTill(req.getValidTill());
		leaveTypeRepo.save(lt);

		// auto-create balance row for every active non-deleted employee
		List<Employee> activeEmps = employeeRepo.findByIsDeletedFalse();
		for (Employee emp : activeEmps) {
			// only create if not already present (safety)
			balanceRepo.findByEmployeeAndLeaveType(emp, lt).orElseGet(() -> {
				EmployeeLeaveBalance bal = new EmployeeLeaveBalance();
				bal.setEmployee(emp);
				bal.setLeaveType(lt);
				bal.setTotalLeaves(req.getYearlyQuota());
				bal.setUsedLeaves(0);
				bal.setRemainingLeaves(req.getYearlyQuota());
				return balanceRepo.save(bal);
			});
		}

		return toLeaveTypeResponse(lt);
	}

	// HR gets all leave types — Employee also uses this for the apply form dropdown
	public List<LeaveTypeResponseDTO> getAllLeaveTypes() {
		return leaveTypeRepo.findAll().stream().map(this::toLeaveTypeResponse).collect(Collectors.toList());
	}

	// HR gets one leave type by id
	public LeaveTypeResponseDTO getLeaveTypeById(Long id) {
		return toLeaveTypeResponse(findLeaveTypeOrThrow(id));
	}

	// HR updates a leave type
	// If yearlyQuota changes — update totalLeaves on all employee balances
	@Transactional
	public LeaveTypeResponseDTO updateLeaveType(Long id, LeaveTypeRequestDTO req) {
		LeaveType lt = findLeaveTypeOrThrow(id);

		boolean quotaChanged = !lt.getYearlyQuota().equals(req.getYearlyQuota());

		lt.setName(req.getName());
		lt.setYearlyQuota(req.getYearlyQuota());
		lt.setUnpaid(req.getUnpaid());
		lt.setValidTill(req.getValidTill());
		leaveTypeRepo.save(lt);

		// if quota changed, update totalLeaves + remainingLeaves on all existing
		// balances
		if (quotaChanged) {
			List<EmployeeLeaveBalance> balances = balanceRepo.findByLeaveType(lt);
			for (EmployeeLeaveBalance bal : balances) {
				int newRemaining = req.getYearlyQuota() - bal.getUsedLeaves();
				bal.setTotalLeaves(req.getYearlyQuota());
				bal.setRemainingLeaves(Math.max(newRemaining, 0));
				balanceRepo.save(bal);
			}
		}

		return toLeaveTypeResponse(lt);
	}

	// HR deletes a leave type (only if no requests reference it)
	@Transactional
	public String deleteLeaveType(Long id) {
		LeaveType lt = findLeaveTypeOrThrow(id);

		// safety — do not delete if leave requests reference this type
		long count = leaveRequestRepo.findAll().stream().filter(r -> r.getLeaveType().getId().equals(id)).count();
		if (count > 0)
			throw new HrException("Cannot delete '" + lt.getName() + "' — " + count + " leave request(s) reference it");

		// delete all balances first
		List<EmployeeLeaveBalance> balances = balanceRepo.findByLeaveType(lt);
		balanceRepo.deleteAll(balances);
		leaveTypeRepo.delete(lt);

		return "Leave type '" + lt.getName() + "' deleted successfully";
	}

	
	//Leave Application
	@Transactional
	public LeaveRequestResponseDTO applyLeave(LeaveApplyRequestDTO req, Long employeeId) {

		Employee emp = findEmployeeOrThrow(employeeId);

		if (Boolean.TRUE.equals(emp.getIsDeleted()))
			throw new HrException("Deleted employee cannot apply for leave");

		LeaveType lt = findLeaveTypeOrThrow(req.getLeaveTypeId());

		// validate dates
		if (req.getEndDate().isBefore(req.getStartDate()))
			throw new HrException("End date cannot be before start date");

		// calculate inclusive days
		long days = req.getStartDate().datesUntil(req.getEndDate().plusDays(1)).count();
		int numberOfDays = (int) days;

		if (numberOfDays <= 0)
			throw new HrException("Number of days must be at least 1");

		// overlap check — cannot apply if dates clash with existing pending/approved
		List<LeaveRequest> overlaps = leaveRequestRepo.findOverlapping(emp, req.getStartDate(), req.getEndDate());
		if (!overlaps.isEmpty())
			throw new HrException("You already have a " + overlaps.get(0).getStatus() + " leave from "
					+ overlaps.get(0).getStartDate() + " to " + overlaps.get(0).getEndDate()
					+ ". Dates cannot overlap.");

		// balance check — use EmployeeLeaveBalance.remainingLeaves
		EmployeeLeaveBalance balance = balanceRepo.findByEmployeeAndLeaveType(emp, lt)
				.orElseThrow(() -> new HrException("No leave balance found for '" + lt.getName()
						+ "'. Please contact HR to set up your balance."));

		// Leave Without Pay 
		if ( balance.getRemainingLeaves() < numberOfDays)
			throw new HrException("Insufficient balance for '" + lt.getName() + "'. Remaining: "
					+ balance.getRemainingLeaves() + " day(s). Requested: " + numberOfDays + " day(s).");

		LeaveRequest leave = new LeaveRequest();
		leave.setEmployee(emp);
		leave.setLeaveType(lt);
		leave.setStartDate(req.getStartDate());
		leave.setEndDate(req.getEndDate());
		leave.setNumberOfDays(numberOfDays);
		leave.setReason(req.getReason());
		leave.setStatus(LeaveStatus.PENDING);
		leave.setAppliedAt(LocalDateTime.now());

		return toResponse(leaveRequestRepo.save(leave));
	}

	// Employee cancels their own request
	// If it was APPROVED — returns the days back to their balance
	@Transactional
	public LeaveRequestResponseDTO cancelLeave(Long requestId, Long employeeId) {
		LeaveRequest leave = findRequestOrThrow(requestId);

		// must be the employee's own request
		if (!leave.getEmployee().getUserId().equals(employeeId))
			throw new HrException("You can only cancel your own leave requests");

		if (leave.getStatus() == LeaveStatus.REJECTED || leave.getStatus() == LeaveStatus.CANCELLED)
			throw new HrException("Cannot cancel a " + leave.getStatus() + " request");

		// if already APPROVED — return days to balance
		if (leave.getStatus() == LeaveStatus.APPROVED) {
			balanceRepo.findByEmployeeAndLeaveType(leave.getEmployee(), leave.getLeaveType()).ifPresent(bal -> {
				bal.setUsedLeaves(bal.getUsedLeaves() - leave.getNumberOfDays());
				bal.setRemainingLeaves(bal.getRemainingLeaves() + leave.getNumberOfDays());
				balanceRepo.save(bal);
			});
		}

		leave.setStatus(LeaveStatus.CANCELLED);
		leave.setActionedAt(LocalDateTime.now());
		return toResponse(leaveRequestRepo.save(leave));
	}

	// Employee views their own leave history — paginated
	public Map<String, Object> getMyLeaves(Long employeeId, int page, int size) {
		Employee emp = findEmployeeOrThrow(employeeId);
		Pageable pageable = PageRequest.of(page, size);
		Page<LeaveRequest> result = leaveRequestRepo.findByEmployeeOrderByAppliedAtDesc(emp, pageable);
		return buildPage(result);
	}

	// Employee views their balance summary — powers the dashboard card (Image 3)
	public List<LeaveBalanceSummaryDTO> getMyBalanceSummary(Long employeeId) {
		Employee emp = findEmployeeOrThrow(employeeId.longValue());
		return balanceRepo.findByEmployee(emp).stream().map(this::toBalanceSummary).collect(Collectors.toList());
	}

	// Manager views requests from their company + department
	// pendingOnly=true → approval queue, pendingOnly=false → full history
	public Map<String, Object> getTeamRequests(Long approverId, boolean pendingOnly, int page, int size) {

		AppUser approver = appUserRepo.findById(approverId).orElseThrow(() -> new HrException("Approver not found"));
		String approverRole = approver.getRole().toString();

		Pageable pageable = PageRequest.of(page, size);

		switch (approverRole) {

		// Manager sees Employee requests from same company + dept
		case "MANAGER" -> {
			
			

			 Employee manager = employeeRepo.findById(approver.getUserId())
			                    .orElseThrow(() -> new HrException(
			                            "Manager approver is not mapped as an Employee"));

			if (manager.getCompanyId() == null || manager.getDepartmentId() == null)
				throw new HrException("Manager must be deployed to a company and department");

			if (pendingOnly) {
				List<LeaveRequest> pending = leaveRequestRepo.findPendingByCompanyAndDeptAndApplicantRole(
						manager.getCompanyId(), manager.getDepartmentId(), UserRole.EMPLOYEE); // only Employee
																									// applicants
				Map<String, Object> res = new LinkedHashMap<>();
				res.put("content", pending.stream().map(this::toResponse).collect(Collectors.toList()));
				res.put("totalItems", pending.size());
				return res;
			}
			return buildPage(leaveRequestRepo.findByCompanyAndDeptAndApplicantRole(manager.getCompanyId(),
					manager.getDepartmentId(), UserRole.EMPLOYEE, pageable));
		}

		// HR sees Manager leave requests only
		case "HR" -> {
			if (pendingOnly) {
				List<LeaveRequest> pending = leaveRequestRepo.findPendingByApplicantRole(UserRole.MANAGER);
				Map<String, Object> res = new LinkedHashMap<>();
				res.put("content", pending.stream().map(this::toResponse).collect(Collectors.toList()));
				res.put("totalItems", pending.size());
				return res;
			}
			return buildPage(leaveRequestRepo.findByApplicantRole(UserRole.MANAGER, pageable));
		}

		// Admin sees HR leave requests
		case "ADMIN" -> {
			if (pendingOnly) {
				List<LeaveRequest> pending = leaveRequestRepo.findPendingByApplicantRole(UserRole.HR);
				Map<String, Object> res = new LinkedHashMap<>();
				res.put("content", pending.stream().map(this::toResponse).collect(Collectors.toList()));
				res.put("totalItems", pending.size());
				return res;
			}
			return buildPage(leaveRequestRepo.findByApplicantRole(UserRole.HR, pageable));
		}

		default -> throw new HrException("Role " + approverRole + " does not have an approval queue");
		}
	}
	
	

	// approves or rejects a leave request
	@Transactional
	public LeaveRequestResponseDTO actionLeave(Long requestId, LeaveActionRequestDTO dto, Long approverId) {

		LeaveRequest leave = findRequestOrThrow(requestId);

AppUser approver = appUserRepo.findById(approverId)
        .orElseThrow(() -> new HrException("Approver not found"));


		//  who applied for this leave? 
		String applicantRole = getEmployeeRole(leave.getEmployee());
		String approverRole = approver.getRole().toString();

		// cannot approve your own leave 
		if (leave.getEmployee().getUserId().equals(approver.getUserId()))
			throw new HrException("You cannot approve your own leave request");

		// only PENDING requests can be actioned 
		if (leave.getStatus() != LeaveStatus.PENDING)
			throw new HrException("Only PENDING requests can be actioned. Current: " + leave.getStatus());

		//  CHAIN OF AUTHORITY CHECK
		validateApprovalAuthority(approver, approverRole, leave.getEmployee(), applicantRole);

		// APPROVED: deduct balance 
		LeaveStatus newStatus = LeaveStatus.valueOf(dto.getAction());

		if (newStatus == LeaveStatus.APPROVED) {
			
				EmployeeLeaveBalance balance = balanceRepo
						.findByEmployeeAndLeaveType(leave.getEmployee(), leave.getLeaveType())
						.orElseThrow(() -> new HrException("No balance found for this leave type"));

				if (balance.getRemainingLeaves() < leave.getNumberOfDays())
					throw new HrException(
							"Insufficient balance at approval time. Remaining: " + balance.getRemainingLeaves());

				balance.setUsedLeaves(balance.getUsedLeaves() + leave.getNumberOfDays());
				balance.setRemainingLeaves(balance.getRemainingLeaves() - leave.getNumberOfDays());
				balanceRepo.save(balance);
			
		}

		// REJECTED: reason is mandatory 
		if (newStatus == LeaveStatus.REJECTED) {
			if (dto.getRejectionReason() == null || dto.getRejectionReason().isBlank())
				throw new HrException("Rejection reason is required");
			leave.setRejectionReason(dto.getRejectionReason());
		}

		leave.setStatus(newStatus);
		leave.setActionedBy(approver);
		leave.setActionedAt(LocalDateTime.now());
		return toResponse(leaveRequestRepo.save(leave));
	}

	
	// HR — VIEW ALL REQUESTS
	

	public Map<String, Object> getAllRequests(String status, int page, int size) {
		Pageable pageable = PageRequest.of(page, size);
		if (status != null && !status.isBlank()) {
			LeaveStatus ls = LeaveStatus.valueOf(status.toUpperCase());
			return buildPage(leaveRequestRepo.findByStatusOrderByAppliedAtDesc(ls, pageable));
		}
		return buildPage(leaveRequestRepo.findAllByOrderByAppliedAtDesc(pageable));
	}

	// HR views any employee's balance
	public List<LeaveBalanceSummaryDTO> getEmployeeBalance(Long employeeId) {
		Employee emp = findEmployeeOrThrow(employeeId);
		return balanceRepo.findByEmployee(emp).stream().map(this::toBalanceSummary).collect(Collectors.toList());
	}

	
	
	
	
	// INTERNAL — used by seeder to assign balance to a new employee

	// Call  from HrDataSeeder after creating a new employee
	// so they get balances for all existing leave types
	@Transactional
	public void assignBalancesToNewEmployee(Employee emp) {
		List<LeaveType> allTypes = leaveTypeRepo.findAll();
		for (LeaveType lt : allTypes) {
			balanceRepo.findByEmployeeAndLeaveType(emp, lt).orElseGet(() -> {
				EmployeeLeaveBalance bal = new EmployeeLeaveBalance();
				bal.setEmployee(emp);
				bal.setLeaveType(lt);
				bal.setTotalLeaves(lt.getYearlyQuota());
				bal.setUsedLeaves(0);
				bal.setRemainingLeaves(lt.getYearlyQuota());
				return balanceRepo.save(bal);
			});
		}
	}

	private Employee findEmployeeOrThrow(Long id) {
		return employeeRepo.findById(id).orElseThrow(() -> new HrException("Employee not found: " + id));
	}

	private LeaveType findLeaveTypeOrThrow(Long id) {
		return leaveTypeRepo.findById(id).orElseThrow(() -> new HrException("Leave type not found: " + id));
	}

	private LeaveRequest findRequestOrThrow(Long id) {
		return leaveRequestRepo.findById(id).orElseThrow(() -> new HrException("Leave request not found: " + id));
	}

	private LeaveTypeResponseDTO toLeaveTypeResponse(LeaveType lt) {
		return new LeaveTypeResponseDTO(lt.getId(), lt.getName(), lt.getYearlyQuota(), lt.getUnpaid(),
				lt.getValidTill());
	}

	private LeaveBalanceSummaryDTO toBalanceSummary(EmployeeLeaveBalance bal) {
		return new LeaveBalanceSummaryDTO(bal.getLeaveType().getId(), bal.getLeaveType().getName(),
				bal.getLeaveType().getValidTill(), bal.getLeaveType().getUnpaid(), bal.getTotalLeaves(),
				bal.getUsedLeaves(), bal.getRemainingLeaves());
	}

	private LeaveRequestResponseDTO toResponse(LeaveRequest r) {
		LeaveRequestResponseDTO res = new LeaveRequestResponseDTO();
		res.setId(r.getId());
		res.setEmployeeId(r.getEmployee().getUserId());
		res.setEmployeeName(r.getEmployee().getFirstName());
		res.setEmployeeCode(r.getEmployee().getEmployeeCode());
		res.setLeaveTypeId(r.getLeaveType().getId());
		res.setLeaveTypeName(r.getLeaveType().getName());
		res.setStartDate(r.getStartDate());
		res.setEndDate(r.getEndDate());
		res.setNumberOfDays(r.getNumberOfDays());
		res.setReason(r.getReason());
		res.setStatus(r.getStatus());
		if (r.getActionedBy() != null) {
			res.setActionedById(r.getActionedBy().getUserId());
			

			if (r.getActionedBy() instanceof Employee emp) {
				res.setActionedByName(emp.getFirstName());
			} else {
				res.setActionedByName(r.getActionedBy().getUsername()); 
			}

		}
		res.setRejectionReason(r.getRejectionReason());
		res.setAppliedAt(r.getAppliedAt());
		res.setActionedAt(r.getActionedAt());
		return res;
	}

	private Map<String, Object> buildPage(Page<LeaveRequest> page) {
		Map<String, Object> res = new LinkedHashMap<>();
		res.put("content", page.getContent().stream().map(this::toResponse).collect(Collectors.toList()));
		res.put("currentPage", page.getNumber());
		res.put("totalItems", page.getTotalElements());
		res.put("totalPages", page.getTotalPages());
		res.put("isLast", page.isLast());
		return res;
	}

	private String getEmployeeRole(Employee emp) {
		// Employee extends AppUser which has role: UserRole enum
		return emp.getRole() != null ? emp.getRole().name() : "EMPLOYEE";
	}
	
	

	private void validateApprovalAuthority(AppUser approver, String approverRole, Employee applicant,
			String applicantRole) {

		switch (applicantRole) {

		//  EMPLOYEE leave → only MANAGER of same company + dept can approve
		case "EMPLOYEE" -> {
			if (!"MANAGER".equals(approverRole))
				throw new HrException(
						"Only a Manager can approve Employee leave requests. " + "Your role: " + approverRole);

			 Employee manager = employeeRepo.findById(approver.getUserId())
			                    .orElseThrow(() -> new HrException(
			                            "Approving Manager is not mapped as an Employee"));

			if (manager.getCompanyId() == null || !manager.getCompanyId().equals(applicant.getCompanyId()))
				throw new HrException("Manager can only approve employees in the same company");

			if (manager.getDepartmentId() == null || !manager.getDepartmentId().equals(applicant.getDepartmentId()))
				throw new HrException("Manager can only approve employees in the same department");
		}

		// MANAGER leave → only HR can approve (no scope restriction)
		case "MANAGER" -> {
			if (!"HR".equals(approverRole))
				throw new HrException("Only HR can approve Manager leave requests. " + "Your role: " + approverRole);
			// HR can approve any manager — no company/dept restriction needed
		}

		//  HR leave → only ADMIN can approve
		case "HR" -> {
			if (!"ADMIN".equals(approverRole))
				throw new HrException("Only Admin can approve HR leave requests. " + "Your role: " + approverRole);
		}

		// ADMIN leave → auto-approved or escalated to System
		case "ADMIN" -> {
			if (!"SYSTEM".equals(approverRole) && !"ADMIN".equals(approverRole))
				throw new HrException("Admin leave requests can only be approved by System or another Admin");
		}

		default -> throw new HrException("Unrecognised applicant role: " + applicantRole);
		}
	}

}
