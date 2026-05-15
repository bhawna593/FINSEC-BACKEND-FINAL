package com.ds.app.serviceImpl;

import com.ds.app.dto.response.CompanyDetailDTO;
import com.ds.app.entity.AllocationHistory;
import com.ds.app.entity.Company;
import com.ds.app.entity.Department;
import com.ds.app.entity.Project;
import com.ds.app.enums.EscalationStatus;
import com.ds.app.exception.HrResourceNotFoundException;
import com.ds.app.repository.AllocationHistoryRepository;
import com.ds.app.repository.CompanyRepository;
import com.ds.app.repository.DepartmentRepository;
import com.ds.app.repository.EmployeeRepository;
import com.ds.app.repository.EscalationRepository;
import com.ds.app.service.AllocationService;
import com.ds.app.service.CompanyService;
import com.ds.app.service.DepartmentService;
import com.ds.app.service.EmployeeService;
import com.ds.app.service.ProjectService;
import com.ds.app.service.ReportService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReportServiceImpl implements ReportService {

	@Autowired
	private EmployeeRepository employeeRepo;
	@Autowired
	private EscalationRepository escalationRepo;
	@Autowired
	private CompanyRepository companyRepo;
	@Autowired
	private DepartmentRepository deptRepo;
	@Autowired
	private EmployeeService employeeService;
	@Autowired
	private AllocationHistoryRepository repo;
	@Autowired
	private CompanyService companyService;
	@Autowired
	private ProjectService projectService;
	@Autowired
	private DepartmentService departmentService;

	// Report 1: Summary dashboard
	// Returns key counts across the whole system
	@Override
	public Map<String, Long> getSummary() {
		Map<String, Long> summary = new LinkedHashMap<>();
		summary.put("totalEmployees", employeeRepo.countByIsDeletedFalse());
		summary.put("escalatedEmployees", employeeRepo.countByIsEscalatedTrue());
		summary.put("openEscalations", escalationRepo.countByStatus(EscalationStatus.OPEN));
		summary.put("inProgressEscalations", escalationRepo.countByStatus(EscalationStatus.IN_PROGRESS));
		summary.put("resolvedEscalations", escalationRepo.countByStatus(EscalationStatus.RESOLVED));
		return summary;
	}

	// Report 2: Count employees per company
	// Returns { "ICICI Bank": 12, "Citi": 8 }
	@Override
	public Map<String, Long> countGroupByCompany() {
		List<Object[]> rows = employeeRepo.countGroupByCompany();
		Map<String, Long> result = new LinkedHashMap<>();
		for (Object[] row : rows) {
			Long companyId = (Long) row[0];
			Long count = (Long) row[1];
			// resolve company name for readable output
			String name = companyRepo.findById(companyId).map(Company::getName).orElse("Company-" + companyId);
			result.put(name, count);
		}
		return result;
	}

	// Report 3: Count employees per department
	// Returns { "Risk & Compliance": 5, "Tech": 10 }
	@Override
	public List<Map<String, Object>> countGroupByDepartment() {

		List<Object[]> rows = employeeRepo.countGroupByDepartment();
		List<Map<String, Object>> result = new ArrayList<>();

		for (Object[] row : rows) {
			Long deptId = (Long) row[0];
			Long count = (Long) row[1];

			Department dept = deptRepo.findById(deptId)
					.orElseThrow(() -> new HrResourceNotFoundException("Department not found: ", deptId));

			Map<String, Object> entry = new LinkedHashMap<>();
			entry.put("departmentId", dept.getId());
			entry.put("departmentName", dept.getName());
			entry.put("employeeCount", count);

			result.add(entry);
		}
		return result;
	}

	// Report 4: Count employees per type
	// Returns { "FRESHER": 20, "EXPERIENCED": 15, "CERTIFIED": 8 }
	@Override
	public Map<String, Long> countGroupByEmployeeType() {
		List<Object[]> rows = employeeRepo.countGroupByEmployeeType();
		Map<String, Long> result = new LinkedHashMap<>();
		for (Object[] row : rows) {
			String type = row[0] != null ? row[0].toString() : "NOT_SET";
			result.put(type, (Long) row[1]);
		}
		return result;
	}

	// Report 5: Count employees per status
	// Returns { "ACTIVE": 40, "INACTIVE": 3, "TERMINATED": 1 }
	@Override
	public Map<String, Long> countGroupByStatus() {
		List<Object[]> rows = employeeRepo.countGroupByStatus();
		Map<String, Long> result = new LinkedHashMap<>();
		for (Object[] row : rows) {
			result.put(row[0].toString(), (Long) row[1]);
		}
		return result;
	}

	// Report 6: Count in a specific company
	@Override
	public long countByCompany(Long companyId) {
		return employeeService.countByCompany(companyId);
	}

	// change----------
	// For project based on company and department
	@Override
	public List<Map<String, Object>> countGroupByDepartmentAndCompany(Long companyId) {

		companyService.findOrThrow(companyId);

		List<Object[]> rows = employeeRepo.countGroupByDepartmentForCompany(companyId);
		List<Map<String, Object>> result = new ArrayList<>();

		for (Object[] row : rows) {
			Long deptId = (Long) row[0];
			Long count = (Long) row[1];

			Department dept = deptRepo.findById(deptId)
					.orElseThrow(() -> new HrResourceNotFoundException("Department not found ", deptId));

			Map<String, Object> entry = new LinkedHashMap<>();
			entry.put("departmentId", dept.getId());
			entry.put("departmentName", dept.getName());
			entry.put("employeeCount", count);

			result.add(entry);
		}

		return result;
	}

	// PROJECT
	@Override
	public List<Map<String, Object>> countGroupByProject(Long companyId, Long departmentId) {

		List<Object[]> rows;

		if (companyId == null && departmentId == null) {
			rows = employeeRepo.countAllProjectsWithEmployeeCount();

		} else if (companyId != null && departmentId == null) {
			rows = employeeRepo.countProjectsByCompany(companyId);

		} else if (companyId == null) {
			rows = employeeRepo.countProjectsByDepartment(departmentId);

		} else {
			rows = employeeRepo.countProjectsByCompanyAndDepartment(companyId, departmentId);
		}

		List<Map<String, Object>> result = new ArrayList<>();

		for (Object[] row : rows) {
			Long projectId = (Long) row[0];
			Long count = (Long) row[1];

			Project p = projectService.findOrThrow(projectId);

			Map<String, Object> entry = new LinkedHashMap<>();
			entry.put("projectId", p.getId());
			entry.put("projectName", p.getName());
			entry.put("employeeCount", count);

			result.add(entry);
		}

		return result;
	}
	
	
	
//----------------------------
	
	
	// Report 7: Count in a specific department
	@Override
	public long countByDepartment(Long deptId) {
		return employeeService.countByDepartment(deptId);
	}

	// Report 8: Company perspective business Report
	@Override
	public Map<String, Map<String, List<String>>> getCompanyPerspectiveReport() {
		List<CompanyDetailDTO> data = employeeRepo.getDetailedCompanyReport();

		return data.stream()
				.collect(
						Collectors.groupingBy(CompanyDetailDTO::getCompanyName,
								Collectors.groupingBy(CompanyDetailDTO::getDepartmentName,
										Collectors.mapping(dto -> dto.getEmployeeName() + " (Project: "
												+ (dto.getProjectName() != null ? dto.getProjectName() : "Bench") + ")",
												Collectors.toList()))));
	}

}
