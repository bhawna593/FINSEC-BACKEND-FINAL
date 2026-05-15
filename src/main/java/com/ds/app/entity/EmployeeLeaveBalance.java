package com.ds.app.entity;

import java.time.LocalDate;
import java.util.List;

import com.ds.app.enums.CertificationStatus;
import com.ds.app.enums.EmployeeExperience;
import com.ds.app.enums.Status;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class EmployeeLeaveBalance {

    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long BalanceId;

    @ManyToOne
    @JoinColumn(name="employee_id")
    private Employee employee;

    @ManyToOne
    @JoinColumn(name="leavetype_id")
    private LeaveType leaveType;

    private Integer totalLeaves;
    private Integer usedLeaves;
    private Integer remainingLeaves;
}

