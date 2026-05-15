package com.ds.app.serviceImpl;


import com.ds.app.dto.request.EmployeeRequestDTO;
import com.ds.app.dto.response.EmployeeResponseDTO;
import com.ds.app.entity.Company;
import com.ds.app.entity.Department;
import com.ds.app.entity.Designation;
import com.ds.app.entity.Employee;
import com.ds.app.entity.UserRole;
import com.ds.app.exception.HrException;
import com.ds.app.exception.HrResourceNotFoundException;
import com.ds.app.repository.DesignationRepository;
import com.ds.app.repository.EmployeeRepository;
import com.ds.app.service.CompanyService;
import com.ds.app.service.DepartmentService;
import com.ds.app.service.EmployeeService;
import com.ds.app.service.ProjectService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class EmployeeServiceImpl implements EmployeeService{

	@Autowired
	private EmployeeRepository employeeRepo;
	@Autowired
	private CompanyService companyService;
	@Autowired
	private DepartmentService departmentService;
	@Autowired
	private ProjectService projectService;
	@Autowired
	private DesignationRepository desigRepo;
	@Autowired
	private AppUserServiceImpl appUserService;

	// Entity -> Response DTO
	public EmployeeResponseDTO toResponse(Employee emp) {
		EmployeeResponseDTO res = new EmployeeResponseDTO();
		res.setUserId(emp.getUserId());
		res.setUsername(emp.getUsername());
		res.setRole(emp.getRole() != null ? emp.getRole().toString() : null);
		res.setFirstName(emp.getFirstName());
		res.setLastName(emp.getLastName());
		res.setEmail(emp.getEmail());
		res.setEmployeeCode(emp.getEmployeeCode());
		res.setEmployeeExperience(emp.getEmployeeExperience());
		res.setCompanyId(emp.getCompanyId());
		res.setDepartmentId(emp.getDepartmentId());
		res.setProjectId(emp.getProjectId());
		res.setDesignationId(emp.getDesignation() != null ? emp.getDesignation().getDesigId() : null);
		res.setManagerId(emp.getManager() != null ? emp.getManager().getUserId() : null);
		res.setCertificationStatus(emp.getCertificationStatus());
		res.setIsEscalated(emp.getIsEscalated());
		res.setCurrentSalary(emp.getCurrentSalary());
		res.setJoiningDate(emp.getJoiningDate());
		res.setStatus(emp.getStatus());
		return res;
	}

	@Override
	public EmployeeResponseDTO registerEmployee(EmployeeRequestDTO req) {
		// Validate required fields
		if (req.getFirstName() == null || req.getFirstName().trim().isEmpty()) {
			throw new HrException("First name is required");
		}
		if (req.getLastName() == null || req.getLastName().trim().isEmpty()) {
			throw new HrException("Last name is required");
		}
		if (req.getEmail() == null || req.getEmail().trim().isEmpty()) {
			throw new HrException("Email is required");
		}
		if (req.getCompanyId() == null) {
			throw new HrException("Company is required");
		}
		if (req.getDepartmentId() == null) {
			throw new HrException("Department is required");
		}
		if (req.getDesignationId() == null) {
			throw new HrException("Designation is required");
		}

		// Fetch company, department, designation, and manager
		Company company = companyService.findOrThrow(req.getCompanyId());
		Department department = departmentService.findOrThrow(req.getDepartmentId());
		Designation designation = desigRepo.findById(req.getDesignationId())
			.orElseThrow(() -> new HrResourceNotFoundException("Designation", req.getDesignationId()));
		
		Employee manager = null;
		if (req.getManagerId() != null) {
			manager = findOrThrow(req.getManagerId());
		}

		// Create AppUser account
		Employee employee = new Employee();
		employee.setUsername(req.getEmail().split("@")[0]); // Use email prefix as username
		employee.setEmail(req.getEmail());
		employee.setPassword(req.getEmployeeCode()); // Temporary password, should be changed by user
		employee.setRole(UserRole.EMPLOYEE); // Default role
		
		// Create AppUser first (via inheritance)
		// Now set employee-specific fields
		employee.setFirstName(req.getFirstName());
		employee.setLastName(req.getLastName());
		employee.setEmployeeCode(req.getEmployeeCode());
		employee.setCompany(company);
		employee.setDepartment(department);
		employee.setDesignation(designation);
		employee.setManager(manager);
		employee.setEmployeeExperience(req.getEmployeeExperience());
		employee.setCertificationStatus(req.getCertificationStatus());
		employee.setCurrentSalary(req.getCurrentSalary() != null ? req.getCurrentSalary() : 0.0);
		employee.setJoiningDate(req.getJoiningDate());
		employee.setStatus(req.getStatus());
		employee.setIsDeleted(false);
		employee.setIsEscalated(false);

		// Register the employee (which extends AppUser)
		Employee savedEmployee = (Employee) appUserService.registerAppUser(employee);
		
		return toResponse(savedEmployee);
	}
	@Override
	// get all employees paginated
	public Map<String, Object> getAllEmployees(int page, int size) {
		Pageable pageable = PageRequest.of(page, size, Sort.by("joiningDate").descending());
		return buildPage(employeeRepo.findByIsDeletedFalse(pageable));

	}
	
	
	@Override
	// get one Employee by userId
	public EmployeeResponseDTO getById(Long userId) {
		Employee emp = findOrThrow(userId);
		return toResponse(emp);
	}
     
	@Override
	// update Employee Profile(HR)
	public EmployeeResponseDTO updateEmployee(Long userId, EmployeeRequestDTO req) {
		Employee emp = findOrThrow(userId);
		if (req.getEmployeeCode() != null)
			emp.setEmployeeCode(req.getEmployeeCode());
		if (req.getEmployeeExperience() != null)
			emp.setEmployeeExperience(req.getEmployeeExperience());
		if (req.getCertificationStatus() != null)
			emp.setCertificationStatus(null);
		if (req.getCurrentSalary() != null)
			emp.setCurrentSalary(req.getCurrentSalary());
		if (req.getJoiningDate() != null)
			emp.setJoiningDate(req.getJoiningDate());
		if (req.getStatus() != null)
			emp.setStatus(req.getStatus());
		return toResponse(employeeRepo.save(emp));
	}
	
	@Override
	// soft Delete
	public String softDelete(Long userId) {
		Employee emp = findOrThrow(userId);
		emp.setIsDeleted(true);
		employeeRepo.save(emp);
		return "Employee deleted successfully";
	}

	// filters paginated
    @Override
	public Map<String,Object> getByCompany(Long companyId,int page,int size){
		 return buildPage(employeeRepo.findByCompany(companyService.findOrThrow(companyId), null));
	 }
    
    @Override
	public Map<String, Object> getByDepartment(Long deptId, int page, int size) {
		return buildPage(
				employeeRepo.findByDepartment(departmentService.findOrThrow(deptId), PageRequest.of(page, size)));
	}
    @Override
	public Map<String, Object> getByProject(Long projectId, int page, int size) {
		return buildPage(employeeRepo.findByProject(projectService.findOrThrow(projectId), PageRequest.of(page, size)));
	}
    @Override
	public Map<String, Object> getEscalated(int page, int size) {
		return buildPage(employeeRepo.findByIsEscalatedTrue(PageRequest.of(page, size)));
	}
    @Override
	public Map<String, Object> getUnassigned(int page, int size) {
		return buildPage(employeeRepo.findByProjectIsNullAndIsDeletedFalse(PageRequest.of(page, size)));
	}
    @Override
	// COUNT helpers for reports
	public long countByCompany(Long companyId) {
		return employeeRepo.countByCompany(companyService.findOrThrow(companyId));
	}
    @Override
	public long countByDepartment(Long deptId) {
		return employeeRepo.countByDepartment(departmentService.findOrThrow(deptId));
	}

	// INTERNAL HELPERS
	public Map<String, Object> buildPage(Page<Employee> page) {
		Map<String, Object> res = new LinkedHashMap<>();
		res.put("content", page.getContent().stream().map(this::toResponse).collect(Collectors.toList()));
		res.put("currentPage", page.getNumber());
		res.put("totalItems", page.getTotalElements());
		res.put("totalPages", page.getTotalPages());
		res.put("isLast", page.isLast());
		return res;
	}
	@Override
	public Employee findOrThrow(Long userId) {
		Employee emp= employeeRepo.findById(userId).orElseThrow(() -> new HrResourceNotFoundException("Employee" , userId));
		if(Boolean.TRUE.equals(emp.getIsDeleted())) {
			throw new HrException("Employee with id: "+userId+" has been deleted and cannot be accessed");
		}
		return emp;
	}

	@Override
	public List<Employee> getEligibleManagers(Long companyId, Long departmentId, Long designationId){
		Designation designation = desigRepo.findById(designationId)
			.orElseThrow(() -> new HrResourceNotFoundException("Designation", designationId));
		
		return employeeRepo.findEligibleManagers(companyId, departmentId, designation.getLevel());
	}
	

}
