package com.ds.app.controller;

import com.ds.app.dto.request.DeallocationRequestDTO;
import com.ds.app.dto.response.AllocationHistoryResponseDTO;
import com.ds.app.entity.AllocationHistory;
import com.ds.app.entity.MyUserDetails;
import com.ds.app.serviceImpl.AllocationServiceImpl;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/finsecure/hr")
public class AllocationController {

    @Autowired private AllocationServiceImpl allocationService;

    // get the logged-in user's ID from JWT via SecurityContext
    private Long getLoggedInUserId() {
        MyUserDetails userDetails = (MyUserDetails) SecurityContextHolder
                .getContext().getAuthentication().getPrincipal();
        return userDetails.getUser().getUserId();
    }
    
    
    
    
    @PreAuthorize("hasAuthority('HR')")
    @PostMapping("/deploy")
    public ResponseEntity<String> deployToUnit(
            @RequestParam Long employeeId,
            @RequestParam Long companyId,
            @RequestParam Long deptId
           ) {
        
        String result = allocationService.deployToUnit(employeeId, companyId, deptId, getLoggedInUserId());
        return ResponseEntity.ok(result);
    }
    
    
    @PreAuthorize("hasAuthority('HR')")
    @PostMapping("/assign-project")
    public ResponseEntity<String> assignToProject(
            @RequestParam Long employeeId,
            @RequestParam Long projectId
           ) {
        
        String result = allocationService.assign(employeeId, projectId, getLoggedInUserId());
        return ResponseEntity.ok(result);
    }
    
    
    
    
    @PreAuthorize("hasAuthority('HR')")
    @PostMapping("/deallocate")
    public ResponseEntity<String> deallocate(@Valid @RequestBody DeallocationRequestDTO req) {
        return ResponseEntity.ok(allocationService.deallocate(req, getLoggedInUserId()));
    }

    // ADMIN + HR can view history
    @PreAuthorize("hasAuthority('HR') or hasAuthority('ADMIN')")
    @GetMapping("/history/{employeeUserId}")
    public ResponseEntity<List<AllocationHistoryResponseDTO>> getHistory(@PathVariable Long employeeUserId) {
        List<AllocationHistory> histories = allocationService.getHistory(employeeUserId);
        List<AllocationHistoryResponseDTO> dtos = histories.stream().map(h -> {
            AllocationHistoryResponseDTO dto = new AllocationHistoryResponseDTO();
            dto.setId(h.getId());
            dto.setEmployeeId(h.getEmployeeId());
            dto.setCompanyId(h.getCompanyId());
            dto.setDepartmentId(h.getDepartmentId());
            dto.setProjectId(h.getProjectId());
            dto.setAction(h.getAction());
            dto.setActionAt(h.getActionAt());
            dto.setPerformedById(h.getPerformedById());
            dto.setPerformerName(h.getPerformerName());
            return dto;
        }).toList();
        return ResponseEntity.ok(dtos);
    }
}
