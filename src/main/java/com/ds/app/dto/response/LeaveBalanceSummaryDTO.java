package com.ds.app.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

// One row in the "Time Account Balances" dashboard card
// Casual Leave  |  Bookable until Dec 31, 2026  |  10 days
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LeaveBalanceSummaryDTO {

    // from LeaveType (master data)
    private Long   leaveTypeId;
    private String leaveTypeName;       // "Casual Leave"
    private LocalDate validTill;        // "Bookable until Dec 31, 2026"
    private Boolean unpaid;

    // from EmployeeLeaveBalance
    private Integer totalLeaves;        // set from LeaveType.yearlyQuota when balance created
    private Integer usedLeaves;
    private Integer remainingLeaves;    // stored directly on entity
}
