package com.ds.app.repository;

import com.ds.app.dto.response.CompanyDetailDTO;
import com.ds.app.entity.Company;
import com.ds.app.entity.Department;
import com.ds.app.entity.Employee;
import com.ds.app.entity.Project;
import com.ds.app.enums.CertificationStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

	
	
	//helpers
	
	 boolean existsByFirstName(String firstName);
    // ── paginated filters ─────────────────────────────────────────────
    Page<Employee> findByIsDeletedFalse(Pageable pageable);
    Page<Employee> findByCompany(Company company, Pageable pageable);
    Page<Employee> findByDepartment(Department department, Pageable pageable);
    Page<Employee> findByProject(Project project, Pageable pageable);
    Page<Employee> findByIsEscalatedTrue(Pageable pageable);
    Page<Employee> findByProjectIsNullAndIsDeletedFalse(Pageable pageable);

    // ── non-paginated for internal use ────────────────────────────────
    List<Employee> findByIsDeletedFalse();

    // ── counts for reports ────────────────────────────────────────────
    long countByCompany(Company company);
    long countByDepartment(Department department);
    long countByIsDeletedFalse();
    long countByIsEscalatedTrue();

    long countByCertificationStatus(CertificationStatus status);

    // ── group by queries — returns [id, count] pairs ──────────────────
    @Query("SELECT e.company.id, COUNT(e) FROM Employee e " +
           "WHERE e.isDeleted = false AND e.company IS NOT NULL " +
           "GROUP BY e.company.id")
    List<Object[]> countGroupByCompany();

    @Query("SELECT e.department.id, COUNT(e) FROM Employee e " +
           "WHERE e.isDeleted = false AND e.department IS NOT NULL " +
           "GROUP BY e.department.id")
    List<Object[]> countGroupByDepartment();

    @Query("SELECT e.employeeExperience, COUNT(e) FROM Employee e " +
           "WHERE e.isDeleted = false " +
           "GROUP BY e.employeeExperience")
    List<Object[]> countGroupByEmployeeType();

    @Query("SELECT e.status, COUNT(e) FROM Employee e " +
           "WHERE e.isDeleted = false " +
           "GROUP BY e.status")
    List<Object[]> countGroupByStatus();
    
    
    @Query("SELECT new com.ds.app.dto.response.CompanyDetailDTO(" +
    	       "c.name, " + 
    	       "d.name, " + 
    	       "CONCAT(e.firstName, ' ', e.lastName), " + // Using first + last name
    	       "p.name) " + 
    	       "FROM Employee e " +
    	       "JOIN e.company c " +
    	       "JOIN e.department d " +
    	       "LEFT JOIN e.project p " + 
    	       "WHERE e.isDeleted = false")
    	List<CompanyDetailDTO> getDetailedCompanyReport();
	
    //SELECT e.department.id,COUNT(e) FROM Employee e" 
    
  
	@Query("SELECT e.department.id, COUNT(e) FROM Employee e " +
		       "JOIN e.company c " +
		       "WHERE e.isDeleted = false " +
		       "AND e.department IS NOT NULL " +
		       "AND c.id = :companyId " +
		       "GROUP BY e.department.id")
		List<Object[]> countGroupByDepartmentForCompany(@Param("companyId") Long companyId);
    

@Query("SELECT e.project.id, COUNT(e) " +
		" FROM Employee e "+
		" WHERE e.isDeleted = false " +
		" AND e.project IS NOT NULL "+
		" GROUP BY e.project.id "
		)
		List<Object[]> countGroupByProject();
 


//PROJECTS BASED ON EMPLOYEE
//@Query(" SELECT e.project.id, COUNT(e) "+
//" FROM Employee e "+
//" JOIN e.project p "+
//" JOIN p.company c "+
//" WHERE e.isDeleted = false "+
//" AND c.id = :companyId "+
//" GROUP BY e.project.id "
//)
//List<Object[]> countGroupByProjectForCompany(@Param("companyId") Long companyId);
//
//
//
//@Query("""
//SELECT e.project.id, COUNT(e)
//FROM Employee e
//JOIN e.project p
//JOIN p.department d
//WHERE e.isDeleted = false
//AND d.id = :departmentId
//GROUP BY e.project.id
//""")
//List<Object[]> countGroupByProjectForDepartment(@Param("departmentId") Long departmentId);
//
//
//@Query("""
//SELECT e.project.id, COUNT(e)
//FROM Employee e
//JOIN e.project p
//JOIN p.company c
//JOIN p.department d
//WHERE e.isDeleted = false
//AND c.id = :companyId
//AND d.id = :departmentId
//GROUP BY e.project.id
//""")
//List<Object[]> countGroupByProjectForCompanyAndDepartment(
//    @Param("companyId") Long companyId,
//    @Param("departmentId") Long departmentId
//);

		
		

@Query("""
SELECT p.id, COUNT(e.id)
FROM Project p
LEFT JOIN Employee e 
       ON e.project = p AND e.isDeleted = false
GROUP BY p.id
""")
List<Object[]> countAllProjectsWithEmployeeCount();





@Query("""
SELECT p.id, COUNT(e.id)
FROM Project p
LEFT JOIN Employee e 
       ON e.project = p AND e.isDeleted = false
WHERE p.company.id = :companyId
GROUP BY p.id
""")
List<Object[]> countProjectsByCompany(@Param("companyId") Long companyId);



@Query("""
SELECT p.id, COUNT(e.id)
FROM Project p
LEFT JOIN Employee e 
       ON e.project = p AND e.isDeleted = false
WHERE p.department.id = :departmentId
GROUP BY p.id
""")
List<Object[]> countProjectsByDepartment(@Param("departmentId") Long departmentId);




@Query("""
SELECT p.id, COUNT(e.id)
FROM Project p
LEFT JOIN Employee e 
       ON e.project = p AND e.isDeleted = false
WHERE p.company.id = :companyId
AND p.department.id = :departmentId
GROUP BY p.id
""")
List<Object[]> countProjectsByCompanyAndDepartment(
    @Param("companyId") Long companyId,
    @Param("departmentId") Long departmentId
);



@Query("""
		SELECT e FROM Employee e
		WHERE e.company.id = :companyId AND
		e.department.id = :departmentId AND
		e.designation.level > :level AND
		e.isDeleted = false
		""")

List<Employee> findEligibleManagers(@Param("companyId") Long companyId,
									@Param("departmentId") Long departmentId, 
									@Param("level") Integer level
);







}