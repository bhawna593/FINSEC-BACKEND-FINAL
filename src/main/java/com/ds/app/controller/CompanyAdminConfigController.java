package com.ds.app.controller;

import com.ds.app.dto.request.CompanyDepartmentRequestDTO;
import com.ds.app.dto.request.CompanyProjectRequestDTO;
import com.ds.app.dto.request.DesignationRequestDTO;
import com.ds.app.dto.response.DepartmentResponseDTO;
import com.ds.app.dto.response.DesignationResponseDTO;
import com.ds.app.dto.response.ProjectResponseDTO;
import com.ds.app.entity.AppUser;
import com.ds.app.entity.CompanyAdmin;
import com.ds.app.entity.MyUserDetails;
import com.ds.app.service.CompanyAdminConfigService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/finsecure/company-admin")
public class CompanyAdminConfigController {

    @Autowired private CompanyAdminConfigService companyAdminConfigService;

    @PreAuthorize("hasAuthority('COMPANY_ADMIN')")
    @GetMapping("/departments")
    public ResponseEntity<List<DepartmentResponseDTO>> getDepartmentsForCompany() {
        return ResponseEntity.ok(companyAdminConfigService.getDepartmentsForCompany(getLoggedInCompanyId()));
    }

    @PreAuthorize("hasAuthority('COMPANY_ADMIN')")
    @PostMapping("/departments")
    public ResponseEntity<DepartmentResponseDTO> createDepartment(@Valid @RequestBody CompanyDepartmentRequestDTO dto) {
        return ResponseEntity.status(201).body(companyAdminConfigService.createDepartment(getLoggedInCompanyId(), dto));
    }

    @PreAuthorize("hasAuthority('COMPANY_ADMIN')")
    @PutMapping("/departments/{id}")
    public ResponseEntity<DepartmentResponseDTO> updateDepartment(@PathVariable Long id, @Valid @RequestBody CompanyDepartmentRequestDTO dto) {
        return ResponseEntity.ok(companyAdminConfigService.updateDepartment(getLoggedInCompanyId(), id, dto));
    }

    @PreAuthorize("hasAuthority('COMPANY_ADMIN')")
    @DeleteMapping("/departments/{id}")
    public ResponseEntity<Void> deleteDepartment(@PathVariable Long id) {
        companyAdminConfigService.deleteDepartment(getLoggedInCompanyId(), id);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasAuthority('COMPANY_ADMIN')")
    @GetMapping("/projects")
    public ResponseEntity<List<ProjectResponseDTO>> getProjectsForCompany() {
        return ResponseEntity.ok(companyAdminConfigService.getProjectsForCompany(getLoggedInCompanyId()));
    }

    @PreAuthorize("hasAuthority('COMPANY_ADMIN')")
    @PostMapping("/projects")
    public ResponseEntity<ProjectResponseDTO> createProject(@Valid @RequestBody CompanyProjectRequestDTO dto) {
        return ResponseEntity.status(201).body(companyAdminConfigService.createProject(getLoggedInCompanyId(), dto));
    }

    @PreAuthorize("hasAuthority('COMPANY_ADMIN')")
    @PutMapping("/projects/{id}")
    public ResponseEntity<ProjectResponseDTO> updateProject(@PathVariable Long id, @Valid @RequestBody CompanyProjectRequestDTO dto) {
        return ResponseEntity.ok(companyAdminConfigService.updateProject(getLoggedInCompanyId(), id, dto));
    }

    @PreAuthorize("hasAuthority('COMPANY_ADMIN')")
    @DeleteMapping("/projects/{id}")
    public ResponseEntity<Void> deleteProject(@PathVariable Long id) {
        companyAdminConfigService.deleteProject(getLoggedInCompanyId(), id);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasAuthority('COMPANY_ADMIN')")
    @GetMapping("/designations")
    public ResponseEntity<List<DesignationResponseDTO>> getDesignationsForCompany() {
        return ResponseEntity.ok(companyAdminConfigService.getDesignationsForCompany(getLoggedInCompanyId()));
    }

    @PreAuthorize("hasAuthority('COMPANY_ADMIN')")
    @PostMapping("/designations")
    public ResponseEntity<DesignationResponseDTO> createDesignation(@Valid @RequestBody DesignationRequestDTO dto) {
        return ResponseEntity.status(201).body(companyAdminConfigService.createDesignation(getLoggedInCompanyId(), dto));
    }

    @PreAuthorize("hasAuthority('COMPANY_ADMIN')")
    @PutMapping("/designations/{id}")
    public ResponseEntity<DesignationResponseDTO> updateDesignation(@PathVariable Long id, @Valid @RequestBody DesignationRequestDTO dto) {
        return ResponseEntity.ok(companyAdminConfigService.updateDesignation(getLoggedInCompanyId(), id, dto));
    }

    @PreAuthorize("hasAuthority('COMPANY_ADMIN')")
    @DeleteMapping("/designations/{id}")
    public ResponseEntity<Void> deleteDesignation(@PathVariable Long id) {
        companyAdminConfigService.deleteDesignation(getLoggedInCompanyId(), id);
        return ResponseEntity.noContent().build();
    }

    private Long getLoggedInCompanyId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        MyUserDetails userDetails = (MyUserDetails) authentication.getPrincipal();
        AppUser user = userDetails.getUser();
        if (user instanceof CompanyAdmin companyAdmin) {
            return companyAdmin.getCompany().getId();
        }
        throw new RuntimeException("User is not a company admin");
    }
}