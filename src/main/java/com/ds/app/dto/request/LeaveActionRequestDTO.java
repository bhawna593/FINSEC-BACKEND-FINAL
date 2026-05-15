package com.ds.app.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

// Manager sends this to approve or reject a leave request
@Data
public class LeaveActionRequestDTO {

    @NotBlank(message = "Action is required")
    @Pattern(regexp = "APPROVED|REJECTED",
             message = "Action must be APPROVED or REJECTED")
    private String action;             // "APPROVED" or "REJECTED"

    // must be provided when action = REJECTED
    private String rejectionReason;
}
