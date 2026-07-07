package com.ds.app.controller;

import com.ds.app.dto.request.CompanyRequestDTO;
import com.ds.app.dto.response.CompanyResponseDTO;
import com.ds.app.dto.response.CompanyWithAdminResponseDTO;
import com.ds.app.entity.MyUserDetails;
import com.ds.app.service.CompanyService;
import com.ds.app.service.DepartmentService;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/finsecure/hr")
public class CompanyController {

    @Autowired private CompanyService companyService;
    @Autowired private DepartmentService departmentService;

    

    @PreAuthorize("hasAuthority('HR') or hasAuthority('ADMIN')")
    @GetMapping("/company")
    public ResponseEntity<List<CompanyResponseDTO>> getAllCompanies() {
        return ResponseEntity.ok(companyService.getAll());
    }

    @PreAuthorize("hasAuthority('HR') or hasAuthority('ADMIN')")
    @GetMapping("/company/{id}")
    public ResponseEntity<CompanyResponseDTO> getCompany(@PathVariable Long id) {
        return ResponseEntity.ok(companyService.getById(id));
    }

    @PreAuthorize("hasAuthority('HR')")
    @PutMapping("/company/{id}")
    public ResponseEntity<CompanyResponseDTO> updateCompany(@PathVariable Long id,
                                                  @RequestBody CompanyRequestDTO updated) {
        return ResponseEntity.ok(companyService.update(id, updated));
    }
    
    
    @PreAuthorize("hasAuthority('HR') or hasAuthority('ADMIN')")
    @PatchMapping("/company/{id}/status")
    public ResponseEntity<CompanyResponseDTO> updateCompanyStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        return ResponseEntity.ok(companyService.updateStatus(id, status));
    }

    /**
     * HR/Admin endpoint: Create a company and invite its admin.
     * POST /finsecure/hr/company/with-admin
     */
    @PreAuthorize("hasAuthority('HR') or hasAuthority('ADMIN')")
    @PostMapping("/company/with-admin")
    public ResponseEntity<?> createCompanyAndInviteAdmin(@Valid @RequestBody CompanyRequestDTO request) {
        try {
            Long hrUserId = getLoggedInUserId();
            CompanyWithAdminResponseDTO response = companyService.createCompanyAndInviteAdmin(request, hrUserId);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(java.util.Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }

    private Long getLoggedInUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        MyUserDetails userDetails = (MyUserDetails) auth.getPrincipal();
        return userDetails.getUser().getUserId();
    }
}

