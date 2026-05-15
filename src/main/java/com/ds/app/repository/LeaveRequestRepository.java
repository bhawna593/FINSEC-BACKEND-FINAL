package com.ds.app.repository;

import com.ds.app.entity.Employee;
import com.ds.app.entity.LeaveRequest;
import com.ds.app.entity.LeaveType;
import com.ds.app.entity.UserRole;
import com.ds.app.enums.LeaveStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface LeaveRequestRepository
        extends JpaRepository<LeaveRequest, Long> {

    // ── employee sees their own requests, newest first ──────────
    Page<LeaveRequest> findByEmployeeOrderByAppliedAtDesc(
            Employee employee, Pageable pageable);

    // ── manager sees ALL requests from their company + dept ──────
    // joined through employee → company/department
    @Query("""
            SELECT lr FROM LeaveRequest lr
            JOIN lr.employee e
            WHERE e.company.id = :companyId
              AND e.department.id = :deptId
              AND e.isDeleted = false
            ORDER BY lr.appliedAt DESC
            """)
    Page<LeaveRequest> findByCompanyAndDept(
            @Param("companyId") Long companyId,
            @Param("deptId")    Long deptId,
            Pageable pageable);

    // ── manager's pending-only approval queue ────────────────────
    @Query("""
            SELECT lr FROM LeaveRequest lr
            JOIN lr.employee e
            WHERE e.company.id = :companyId
              AND e.department.id = :deptId
              AND lr.status = 'PENDING'
              AND e.isDeleted = false
            ORDER BY lr.appliedAt ASC
            """)
    List<LeaveRequest> findPendingByCompanyAndDept(
            @Param("companyId") Long companyId,
            @Param("deptId")    Long deptId);

    // ── HR: all requests, newest first ──────────────────────────
    Page<LeaveRequest> findAllByOrderByAppliedAtDesc(Pageable pageable);

    // ── HR: filter by status ────────────────────────────────────
    Page<LeaveRequest> findByStatusOrderByAppliedAtDesc(
            LeaveStatus status, Pageable pageable);

    // ── overlap check — prevent double booking ───────────────────
    // checks PENDING + APPROVED only (not rejected/cancelled)
    @Query("""
            SELECT lr FROM LeaveRequest lr
            WHERE lr.employee = :employee
              AND lr.status IN ('PENDING', 'APPROVED')
              AND lr.startDate <= :endDate
              AND lr.endDate   >= :startDate
            """)
    List<LeaveRequest> findOverlapping(
            @Param("employee")  Employee employee,
            @Param("startDate") LocalDate startDate,
            @Param("endDate")   LocalDate endDate);
    
    
    
    
    
    
    
    
    
    @Query("""
    	    SELECT lr FROM LeaveRequest lr
    	    JOIN lr.employee e
    	    WHERE e.company.id = :companyId
    	      AND e.department.id = :deptId
    	      AND e.role = :role
    	      AND e.isDeleted = false
    	    ORDER BY lr.appliedAt DESC
    	    """)
    	Page<LeaveRequest> findByCompanyAndDeptAndApplicantRole(
    	        @Param("companyId") Long companyId,
    	        @Param("deptId")    Long deptId,
    	        @Param("role")      UserRole role,
    	        Pageable pageable);

    	@Query("""
    	    SELECT lr FROM LeaveRequest lr
    	    JOIN lr.employee e
    	    WHERE e.company.id = :companyId
    	      AND e.department.id = :deptId
    	      AND e.role = :role
    	      AND lr.status = 'PENDING'
    	      AND e.isDeleted = false
    	    ORDER BY lr.appliedAt ASC
    	    """)
    	List<LeaveRequest> findPendingByCompanyAndDeptAndApplicantRole(
    	        @Param("companyId") Long companyId,
    	        @Param("deptId")    Long deptId,
    	        @Param("role")      UserRole role);

    	// HR sees Manager applicants — no company/dept restriction
    	@Query("""
    	    SELECT lr FROM LeaveRequest lr
    	    JOIN lr.employee e
    	    WHERE e.role = :role
    	      AND e.isDeleted = false
    	    ORDER BY lr.appliedAt DESC
    	    """)
    	Page<LeaveRequest> findByApplicantRole(
    	        @Param("role") UserRole role,
    	        Pageable pageable);

    	@Query("""
    	    SELECT lr FROM LeaveRequest lr
    	    JOIN lr.employee e
    	    WHERE e.role = :role
    	      AND lr.status = 'PENDING'
    	      AND e.isDeleted = false
    	    ORDER BY lr.appliedAt ASC
    	    """)
    	List<LeaveRequest> findPendingByApplicantRole(@Param("role") UserRole role);

}
