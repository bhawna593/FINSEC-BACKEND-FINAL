package com.ds.app.dto.response;

import com.ds.app.enums.LeaveStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

// Full leave request details returned to caller
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LeaveRequestResponseDTO {

    private Long         id;

    // employee who applied
    private Long      employeeId;
    private String       employeeName;   // firstName only (no lastName in Employee)
    private String       employeeCode;

    // leave type master data snapshot
    private Long         leaveTypeId;
    private String       leaveTypeName;

    private LocalDate    startDate;
    private LocalDate    endDate;
    private Integer      numberOfDays;

    private String       reason;         // matches LeaveRequest.reason
    private LeaveStatus  status;

    // who approved/rejected
    private Long      actionedById;
    private String       actionedByName;
    private String       rejectionReason;

    private LocalDateTime appliedAt;
    private LocalDateTime actionedAt;
}
