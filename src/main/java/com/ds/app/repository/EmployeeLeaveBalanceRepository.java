package com.ds.app.repository;

import com.ds.app.entity.Employee;
import com.ds.app.entity.EmployeeLeaveBalance;
import com.ds.app.entity.LeaveType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeLeaveBalanceRepository
        extends JpaRepository<EmployeeLeaveBalance, Long> {

    // all balances for one employee — used for dashboard card
    List<EmployeeLeaveBalance> findByEmployee(Employee employee);

    // specific balance for one employee + one leave type
    Optional<EmployeeLeaveBalance> findByEmployeeAndLeaveType(
            Employee employee, LeaveType leaveType);

    // all balances for a specific leave type
    // used when HR changes yearlyQuota — update everyone
    List<EmployeeLeaveBalance> findByLeaveType(LeaveType leaveType);
}

