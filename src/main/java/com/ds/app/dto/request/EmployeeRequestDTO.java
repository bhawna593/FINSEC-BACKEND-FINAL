package com.ds.app.dto.request;

import com.ds.app.enums.CertificationStatus;
import com.ds.app.enums.EmployeeExperience;
import com.ds.app.enums.Status;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

import java.time.LocalDate;

// Used by HR to create or update an employee profile
@Data
public class EmployeeRequestDTO {

	// Personal info (used in registration)
	@NotBlank(message = "First name is required")
	private String firstName;
	
	@NotBlank(message = "Last name is required")
	private String lastName;
	
	@NotBlank(message = "Email is required")
	@Email(message = "Email should be valid")
	private String email;

	@NotBlank(message = "Employee Code is Required")
    private String employeeCode;       // e.g. EMP-001
    
	// Organization assignment (used in registration)
	private Long companyId;
	private Long departmentId;
	private Long designationId;
	private Long managerId;
    
	@NotNull(message="Employee Experience status  is required")
    private EmployeeExperience employeeExperience; // FRESHER / EXPERIENCED 
    
	@NotNull(message="Employee Certification needed")
	private CertificationStatus certificationStatus;
   // private Boolean isCertified=false;
    
    @PositiveOrZero(message="Salary cannot be negative")
    private Double currentSalary;
    
    @NotNull(message = "Joining date is Required")
    private LocalDate joiningDate;

    
    @NotNull(message ="Status cannot be not Null")
    private Status status;             // ACTIVE / INACTIVE / TERMINATED
}

