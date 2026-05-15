package com.ds.app.controller;

import com.ds.app.dto.request.LeaveActionRequestDTO;
import com.ds.app.dto.request.LeaveApplyRequestDTO;
import com.ds.app.dto.request.LeaveTypeRequestDTO;
import com.ds.app.dto.response.LeaveBalanceSummaryDTO;
import com.ds.app.dto.response.LeaveRequestResponseDTO;
import com.ds.app.dto.response.LeaveTypeResponseDTO;
import com.ds.app.entity.MyUserDetails;
import com.ds.app.serviceImpl.LeaveServiceImpl;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/finsecure/hr")
public class LeaveController {

    @Autowired private LeaveServiceImpl leaveService;

    //helper: extract logged-in userId from JWT 
    private Long getLoggedInUserId() {
        MyUserDetails u = (MyUserDetails) SecurityContextHolder
                .getContext().getAuthentication().getPrincipal();
        return u.getUser().getUserId();
    }

   
    //  HR — LEAVE TYPE MASTER DATA (fully configurable)
    

    // HR creates a leave type + auto-creates balance for all employees
    @PreAuthorize("hasAuthority('MANAGE_LEAVE_TYPE') or hasAuthority('ADMIN')")
    @PostMapping("/types")
    public ResponseEntity<LeaveTypeResponseDTO> createType(@Valid @RequestBody LeaveTypeRequestDTO req) {
        return new ResponseEntity<>(leaveService.createLeaveType(req), HttpStatus.CREATED);
    }

    // Anyone can read leave types — employees need this for the apply form dropdown
    @PreAuthorize("hasAnyAuthority('APPLY_LEAVE','APPROVE_LEAVE','MANAGE_LEAVE_TYPE','ADMIN')")
    @GetMapping("/types")
    public ResponseEntity<List<LeaveTypeResponseDTO>> getAllTypes() {
        return ResponseEntity.ok(leaveService.getAllLeaveTypes());
    }

    // HR gets single leave type
    @PreAuthorize("hasAuthority('MANAGE_LEAVE_TYPE') or hasAuthority('ADMIN')")
    @GetMapping("/types/{id}")
    public ResponseEntity<LeaveTypeResponseDTO> getTypeById(@PathVariable Long id) {
        return ResponseEntity.ok(leaveService.getLeaveTypeById(id));
    }

    // HR updates leave type — if yearlyQuota changes, all balances updated too
    @PreAuthorize("hasAuthority('MANAGE_LEAVE_TYPE') or hasAuthority('ADMIN')")
    @PutMapping("/types/{id}")
    public ResponseEntity<LeaveTypeResponseDTO> updateType(
            @PathVariable Long id,
            @Valid @RequestBody LeaveTypeRequestDTO req) {
        return ResponseEntity.ok(leaveService.updateLeaveType(id, req));
    }

    // HR deletes leave type — blocked if requests reference it
    @PreAuthorize("hasAuthority('MANAGE_LEAVE_TYPE') or hasAuthority('ADMIN')")
    @DeleteMapping("/types/{id}")
    public ResponseEntity<String> deleteType(@PathVariable Long id) {
        return ResponseEntity.ok(leaveService.deleteLeaveType(id));
    }

   

    // Employee applies for leave — userId taken from JWT token
    @PreAuthorize("hasAuthority('APPLY_LEAVE')")
    @PostMapping("/apply")
    public ResponseEntity<LeaveRequestResponseDTO> apply(
            @Valid @RequestBody LeaveApplyRequestDTO req) {
        return new ResponseEntity<>(
                leaveService.applyLeave(req, getLoggedInUserId()), HttpStatus.CREATED);
    }

    // Employee views their own leave history — paginated
    @PreAuthorize("hasAuthority('APPLY_LEAVE')")
    @GetMapping("/my/requests")
    public ResponseEntity<Map<String, Object>> myRequests(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(leaveService.getMyLeaves(getLoggedInUserId(), page, size));
    }

    // Employee sees their balance summary — powers dashboard card (Image 3)
    // GET /finsecure/leave/my/balance
    @PreAuthorize("hasAuthority('APPLY_LEAVE')")
    @GetMapping("/my/balance")
    public ResponseEntity<List<LeaveBalanceSummaryDTO>> myBalance() {
        return ResponseEntity.ok(leaveService.getMyBalanceSummary(getLoggedInUserId()));
    }

    // Employee cancels their own pending or approved leave
    @PreAuthorize("hasAuthority('APPLY_LEAVE')")
    @PatchMapping("/request/{id}/cancel")
    public ResponseEntity<LeaveRequestResponseDTO> cancel(@PathVariable Long id) {
        return ResponseEntity.ok(leaveService.cancelLeave(id, getLoggedInUserId()));
    }

   

    // MANAGER views team requests — pendingOnly=true gives approval queue
    @PreAuthorize("hasAuthority('APPROVE_LEAVE') or hasAuthority('ADMIN')")
    @GetMapping("/team/requests")
    public ResponseEntity<Map<String, Object>> teamRequests(
            @RequestParam(defaultValue = "false") boolean pendingOnly,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(
                leaveService.getTeamRequests(getLoggedInUserId(), pendingOnly, page, size));
    }

    // approves or rejects a request
    @PreAuthorize("hasAuthority('APPROVE_LEAVE') or hasAuthority('ADMIN') or hasAuthority('System')")
    @PatchMapping("/request/{id}/action")
    public ResponseEntity<LeaveRequestResponseDTO> action(
            @PathVariable Long id,
            @Valid @RequestBody LeaveActionRequestDTO dto) {
        return ResponseEntity.ok(leaveService.actionLeave(id, dto, getLoggedInUserId()));
    }



  
    //  HR — VIEW ALL (ADMIN visibility)
   
    // HR sees all leave requests — optional status filter
    @PreAuthorize("hasAuthority('APPROVE_LEAVE') or hasAuthority('ADMIN')")
    @GetMapping("/requests")
    public ResponseEntity<Map<String, Object>> allRequests(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(leaveService.getAllRequests(status, page, size));
    }

    // HR views any employee's balance
    @PreAuthorize("hasAuthority('APPROVE_LEAVE') or hasAuthority('ADMIN')")
    @GetMapping("/balance/employee/{employeeId}")
    public ResponseEntity<List<LeaveBalanceSummaryDTO>> empBalance(
            @PathVariable Long employeeId) {
        return ResponseEntity.ok(leaveService.getEmployeeBalance(employeeId));
    }
}
