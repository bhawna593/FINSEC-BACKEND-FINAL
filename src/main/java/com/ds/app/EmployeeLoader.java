//package com.ds.app;
//
//import com.ds.app.entity.*;
//
//
//import com.ds.app.enums.AllocationAction;
//import com.ds.app.enums.CertificationStatus;
//import com.ds.app.enums.EmployeeExperience;
//import com.ds.app.enums.EscalationStatus;
//import com.ds.app.repository.*;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.CommandLineRunner;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.stereotype.Component;
//
//
//import java.time.LocalDate;
//import java.time.LocalDateTime;
//import java.util.List;
//
//
//@Component
//public class EmployeeLoader implements CommandLineRunner {
//
//
//    @Autowired private AppUserRepository userRepo;
//    @Autowired private EmployeeRepository employeeRepo;
//    @Autowired private CompanyRepository companyRepo;
//    @Autowired private DepartmentRepository deptRepo;
//    @Autowired private ProjectRepository projectRepo;
//    @Autowired private EscalationRepository escalationRepo;
//    @Autowired private AppraisalRepository appraisalRepo;
//    @Autowired private AllocationHistoryRepository historyRepo;
//    @Autowired private PasswordEncoder passwordEncoder;
//
//
//    @Override
//    public void run(String... args) {
//
//        System.out.println("[EmployeeSeeder] Starting data seed...");
//
//        String username = "abhi";
//
//        if (!userRepo.existsByUsername(username)) {
//            Employee emp9 = buildEmployee(
//                    "EMP-009",
//                    "Abhi",
//                    "Singh",
//                    username,
//                    "Emp123",
//                    UserRole.EMPLOYEE,
//                    50000.0,
//                    LocalDate.of(2026, 4, 1),
//                    null, null, null
//            );
//
//            employeeRepo.save(emp9);
//        }
//    }
//    
//    
//    private Employee buildEmployee(
//            String code,
//            String firstName,
//            String lastName,
//            String username,
//            String rawPassword,
//            UserRole role,
//            Double salary,
//            LocalDate joiningDate,
//            Company company,
//            Department dept,
//            Project project) {
//
//        Employee e = new Employee();
//        e.setUsername(username);
//        e.setPassword(passwordEncoder.encode(rawPassword));
//        e.setRole(role);
//        e.setIsAccountLocked(false);
//        e.setFailedLoginAttemptsCount(0);
//
//        e.setEmployeeCode(code);
//        e.setFirstName(firstName);
//        e.setLastName(lastName);
//        e.setEmail(username + "@company.com");
//
//        e.setCurrentSalary(salary);
//        e.setJoiningDate(joiningDate);
//        e.setCompany(company);
//        e.setDepartment(dept);
//        e.setProject(project);
//
//        e.setIsEscalated(false);
//        e.setIsDeleted(false);
//        e.setEmployeeExperience(EmployeeExperience.FRESHER);
//
//        return e;
//    }
//
//
//    
//}
//
//
//
//
//
//
//
//
//
//
//
//
//
//
