package com.ds.app.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

// Employee uses this to apply for leave
// leaveTypeId  = id from LeaveType table (configurable master data)
// reason       = mapped to LeaveRequest.reason field
@Data
public class LeaveApplyRequestDTO {

    @NotNull(message = "Leave type is required")
    private Long leaveTypeId;          // FK to LeaveType.id

    @NotNull(message = "Start date is required")
    private LocalDate startDate;

    @NotNull(message = "End date is required")
    private LocalDate endDate;

    private String reason;             // optional comment from employee
}
