package com.ds.app.controller;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ds.app.dto.request.EmployeeRequestDTO;
import com.ds.app.dto.response.EmployeeResponseDTO;
import com.ds.app.entity.MyUserDetails;
import com.ds.app.service.EmployeeService;
import com.ds.app.serviceImpl.EscalationServiceImpl;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/finsecure/hr")
public class EmployeeController {

	@Autowired
	private EscalationServiceImpl escalationService;
	@Autowired
	private EmployeeService employeeService;

	private Long getLoggedInUserId() {
		MyUserDetails userDetails = (MyUserDetails) SecurityContextHolder.getContext().getAuthentication()
				.getPrincipal();
		return userDetails.getUser().getUserId();
	}

	private String getLoggedInRole() {
		MyUserDetails userDetails = (MyUserDetails) SecurityContextHolder.getContext().getAuthentication()
				.getPrincipal();
		return userDetails.getUser().getRole().toString();
	}

	@Operation(summary = "Get Employees", description = "Fetch All Employees (HR/ADMIN)")
	@PreAuthorize("hasAuthority('HR') or hasAuthority('ADMIN')")
	@GetMapping("/employees")
	public ResponseEntity<Map<String, Object>> getAllEmployees(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {
		return ResponseEntity.ok(employeeService.getAllEmployees(page, size));
	}

	@Operation(summary = "Register New Employee", description = "Register a new employee with designation and manager (HR/ADMIN)")
	@PreAuthorize("hasAuthority('HR') or hasAuthority('ADMIN')")
	@PostMapping("/employees")
	public ResponseEntity<EmployeeResponseDTO> registerEmployee(@Valid @RequestBody EmployeeRequestDTO req) {
		EmployeeResponseDTO employee = employeeService.registerEmployee(req);
		return ResponseEntity.status(HttpStatus.CREATED).body(employee);
	}
	
	
	@Operation(summary = "Get with Employee Id", description = "Fetch user details by ID (HR/Admin/Employee)")
	@PreAuthorize("hasAuthority('HR') or hasAuthority('ADMIN') or hasAuthority('EMPLOYEE')")
	@GetMapping("/employees/{userId}")
	public ResponseEntity<EmployeeResponseDTO> getEmployee(@PathVariable Long userId) {
		return ResponseEntity.ok(employeeService.getById(userId));
	}

	// dedicated salary endpoint — EMPLOYEE sees their own salary after appraisal
	@Operation(summary = "Get Salary", description = "Fetch Employee Salary (HR/Admin/Employee)")
	@PreAuthorize("hasAuthority('HR') or hasAuthority('ADMIN') or hasAuthority('EMPLOYEE')")
	@GetMapping("/employees/{userId}/salary")
	public ResponseEntity<Map<String, Object>> getEmployeeSalary(@PathVariable Long userId) {
		EmployeeResponseDTO emp = employeeService.getById(userId);
		return ResponseEntity.ok(Map.of("userId", emp.getUserId(), "salary", emp.getCurrentSalary()));
	}

	@PreAuthorize("hasAuthority('HR')")
	@Operation(summary = "Update Employee", description = "update Employee with id (HR)")
	@PutMapping("/employees/{userId}")
	public ResponseEntity<EmployeeResponseDTO> updateEmployee(@PathVariable Long userId,
			@Valid @RequestBody EmployeeRequestDTO req) {
		return ResponseEntity.ok(employeeService.updateEmployee(userId, req));
	}
	
	@Operation(summary = "Delete Employee(Soft delete)", description = "Set isDeleted True (HR/ADMIN) ")
	@PreAuthorize("hasAuthority('HR') or hasAuthority('ADMIN')")
	@DeleteMapping("/employees/{userId}")
	public ResponseEntity<String> deleteEmployee(@PathVariable Long userId) {
		return ResponseEntity.ok(employeeService.softDelete(userId));
	}

	
	@Operation(summary = "Get Employees in a company")
	@PreAuthorize("hasAuthority('HR') or hasAuthority('ADMIN')")
	@GetMapping("/employees/company/{companyId}")
	public ResponseEntity<Map<String, Object>> getByCompany(@PathVariable Long companyId,
			@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
		return ResponseEntity.ok(employeeService.getByCompany(companyId, page, size));
	}

	@Operation(summary = "Get Employees in a Department")
	@PreAuthorize("hasAuthority('HR') or hasAuthority('ADMIN')")
	@GetMapping("/employees/department/{deptId}")
	public ResponseEntity<Map<String, Object>> getByDepartment(@PathVariable Long deptId,
			@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
		return ResponseEntity.ok(employeeService.getByDepartment(deptId, page, size));
	}

	
	@Operation(summary = "Get Employees in a project")
	@PreAuthorize("hasAuthority('HR') or hasAuthority('ADMIN')")
	@GetMapping("/employees/project/{projectId}")
	public ResponseEntity<Map<String, Object>> getByProject(@PathVariable Long projectId,
			@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
		return ResponseEntity.ok(employeeService.getByProject(projectId, page, size));
	}

	@Operation(summary = "Get Employees not been assigned",description = "Project not assigned to an active employee")
	@PreAuthorize("hasAuthority('HR') or hasAuthority('ADMIN')")
	@GetMapping("/employees/unassigned")
	public ResponseEntity<Map<String, Object>> getUnassigned(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {
		return ResponseEntity.ok(employeeService.getUnassigned(page, size));
	}

	@Operation(summary = "Get Eligible Managers", description = "Fetch eligible managers for a given designation in same company and department (HR/ADMIN)")
	@PreAuthorize("hasAuthority('HR') or hasAuthority('ADMIN')")
	@GetMapping("/employees/eligible-managers")
	public ResponseEntity<List<EmployeeResponseDTO>> getEligibleManagers(
			@RequestParam Long companyId,
			@RequestParam Long departmentId,
			@RequestParam Long designationId) {
		List<EmployeeResponseDTO> managers = employeeService.getEligibleManagers(companyId, departmentId, designationId)
			.stream()
			.map(this::convertToResponseDTO)
			.collect(Collectors.toList());
		return ResponseEntity.ok(managers);
	}

	private EmployeeResponseDTO convertToResponseDTO(com.ds.app.entity.Employee emp) {
		EmployeeResponseDTO res = new EmployeeResponseDTO();
		res.setUserId(emp.getUserId());
		res.setUsername(emp.getUsername());
		res.setFirstName(emp.getFirstName());
		res.setLastName(emp.getLastName());
		res.setEmail(emp.getEmail());
		res.setEmployeeCode(emp.getEmployeeCode());
		res.setCurrentSalary(emp.getCurrentSalary());
		return res;
	}

	@Operation(summary = "Get my escalations", description = "Fetch escalatioons of employee logged in (EMPLOYEE)")
	@PreAuthorize("hasAuthority('EMPLOYEE')")
	@GetMapping("/my-escalations")
	public ResponseEntity<Map<String, Object>> getMyEscalations(

			@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {

		Long currentUserId = getLoggedInUserId();

		return ResponseEntity.ok(escalationService.getForEmployee(currentUserId, getLoggedInRole(), page, size));
	}

}
