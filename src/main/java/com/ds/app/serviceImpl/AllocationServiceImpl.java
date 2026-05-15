package com.ds.app.serviceImpl;

import com.ds.app.client.AssetsServiceClient;
import com.ds.app.client.TimesheetServiceClient;
import com.ds.app.client.TrainingServiceClient;
import com.ds.app.dto.request.AllocationRequestDTO;
import com.ds.app.dto.request.DeallocationRequestDTO;
import com.ds.app.entity.*;
import com.ds.app.enums.AllocationAction;
import com.ds.app.exception.HrBusinessRuleException;
import com.ds.app.exception.HrException;
import com.ds.app.repository.AllocationHistoryRepository;
import com.ds.app.repository.EmployeeRepository;
import com.ds.app.service.AllocationService;
import com.ds.app.service.CompanyService;
import com.ds.app.service.DepartmentService;
import com.ds.app.service.EmailService;
import com.ds.app.service.EmployeeService;
import com.ds.app.service.ProjectService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AllocationServiceImpl implements AllocationService{

    @Autowired private EmployeeRepository employeeRepo;
    @Autowired private EmployeeService employeeService;
    @Autowired private CompanyService companyService;
    @Autowired private DepartmentService departmentService;
    @Autowired private ProjectService projectService;
    @Autowired private AllocationHistoryRepository historyRepo;
    @Autowired private EmailService emailService;
  
    // cross-module check stubs — replace internals when teams are ready
    @Autowired private TrainingServiceClient trainingClient;
    @Autowired private TimesheetServiceClient timesheetClient;
    @Autowired private AssetsServiceClient assetsClient;
    
    
    
    
    @Override
    @Transactional
    public String deployToUnit(Long employeeId, Long companyId, Long deptId, Long performedByUserId) {
        Employee emp = employeeService.findOrThrow(employeeId);
        Employee performer = employeeService.findOrThrow(performedByUserId);
        Company company = companyService.findOrThrow(companyId);
        Department dept = departmentService.findOrThrow(deptId);

        // Business Rules for Deployment
        if ("INACTIVE".equals(company.getStatus()))
            throw new HrBusinessRuleException("Cannot deploy to an inactive company.");
        if ("INACTIVE".equals(dept.getStatus()))
            throw new HrBusinessRuleException("Cannot deploy to an inactive department.");

        // Update State
        emp.setCompany(company);
        emp.setDepartment(dept);
        employeeRepo.save(emp);

        // History & Email
        saveHistory(emp.getUserId(), emp.getFirstName(), companyId, deptId, 
                    null, AllocationAction.DEPLOYEED, performedByUserId, performer.getFirstName());
        
        emailService.sendAllocationEmail(emp.getEmail(), emp.getFirstName(), 
                                        company.getName(), dept.getName(), null);

        return "Employee deployed to " + company.getName() + " successfully";
    }

    
    
    
    @Override
    @Transactional
    public String assign(Long employeeId, Long projectId, Long performedByUserId) {
        Employee emp = employeeService.findOrThrow(employeeId);
        Employee performer = employeeService.findOrThrow(performedByUserId);
        Project project = projectService.findOrThrow(projectId);

        // 1. Validations
        if (emp.getCompany() == null) 
            throw new HrBusinessRuleException("Employee must be deployed to a company before project assignment.");
        
        if (!(emp.getCompany().getId()).equals(project.getCompanyId()))
            throw new HrBusinessRuleException("Project belongs to a different company than the employee's current deployment.");

        if ("INACTIVE".equals(project.getStatus()) || "COMPLETED".equals(project.getStatus()))
            throw new HrBusinessRuleException("Project is not active.");

        
        
    //  cross-module checks
        // Training check — is employee certified / training done?
        
        if (!trainingClient.isEmployeeCertified(emp.getUserId()))
            throw new HrBusinessRuleException("Employee has not completed training. Cannot assign to project.");

        
        // Timesheet check — does employee have an active timesheet?
        
        if (!timesheetClient.hasActiveTimesheet(emp.getUserId()))
            throw new HrBusinessRuleException("Employee has no active timesheet. Cannot assign.");
        

        // Assets check — does employee have open asset issues?
        if (!assetsClient.hasNoOpenIssues(emp.getUserId()))
            throw new HrBusinessRuleException("Employee has open asset issues. Resolve before assigning.");
        
        

        
        
        // 3. Update State
        emp.setProject(project);
        employeeRepo.save(emp);

        
        // 4. History
        saveHistory(emp.getUserId(), emp.getFirstName(), emp.getCompany().getId(), 
                    emp.getDepartment().getId(), project.getId(), 
                    AllocationAction.ASSIGNED, performedByUserId, performer.getFirstName());
        //5.email
        emailService.sendAllocationEmail(
                emp.getEmail(), emp.getFirstName(),emp.getCompany().getName(),
                emp.getDepartment().getName(),
                project != null ? project.getName() : null
            );
        return "Employee assigned to project " + project.getName();
    }

    

    
    @Override
    @Transactional
    public String deallocate(DeallocationRequestDTO req, Long performedByUserId) {

        Employee emp = employeeService.findOrThrow(req.getEmployeeUserId());
        Employee performer = employeeService.findOrThrow(performedByUserId);

        // snapshot BEFORE nulling — history captures where they were
        saveHistory(
            emp.getUserId().longValue(),
            emp.getFirstName(),
            emp.getCompanyId(), 
            emp.getDepartmentId(),
            emp.getProjectId(),
            AllocationAction.DEALLOCATED,
            performedByUserId,
            performer.getFirstName()
        );

        switch (req.getType().toUpperCase()) {
            case "PROJECT"    -> emp.setProject(null);
            case "DEPARTMENT" -> { emp.setDepartment(null); emp.setProject(null); }
            case "COMPANY"       -> { emp.setCompany(null); emp.setDepartment(null); emp.setProject(null); }
            default           -> throw new HrException("Invalid type. Use PROJECT / DEPARTMENT / COMPANY");
        }

        employeeRepo.save(emp);
        
        emailService.sendDeallocationEmail(emp.getEmail(), emp.getFirstName(), req.getType());
       
        return "Employee deallocated (" + req.getType() + ") successfully";
    }

    
    @Override
    public List<AllocationHistory> getHistory(Long l) {
        return historyRepo.findByEmployeeIdOrderByActionAtAsc(l);
    }

   
    private void saveHistory(Long empId, String employeeName,Long companyId, Long deptId,
                              Long projectId, AllocationAction action, Long performedById,String performerName) {
        AllocationHistory h = new AllocationHistory();
        h.setEmployeeId(empId);
        h.setEmployeeName(employeeName);
        h.setCompanyId(companyId);
        h.setDepartmentId(deptId);
        h.setProjectId(projectId);
        h.setAction(action);
        h.setActionAt(LocalDateTime.now());
        h.setPerformedById(performedById);
        h.setPerformerName(performerName);
        historyRepo.save(h);
    }




	
}
