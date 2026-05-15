package com.ds.app.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.ds.app.enums.CertificationStatus;
import com.ds.app.enums.EmployeeExperience;
import com.ds.app.enums.LeaveStatus;
import com.ds.app.enums.Status;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
public class LeaveRequest {

    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name= "Leaverequest_id")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "employee_id")
    private Employee employee;

    @ManyToOne
    @JoinColumn(name = "leavetype_id")
    private LeaveType leaveType;

    private LocalDate startDate;
    private LocalDate endDate;
    private Integer numberOfDays;

    private String reason;

    @Enumerated(EnumType.STRING)
    private LeaveStatus status; 

    private LocalDateTime appliedAt;
    private LocalDateTime actionedAt;

    @ManyToOne
    
    private AppUser actionedBy; 
    
    private String rejectionReason;
}

