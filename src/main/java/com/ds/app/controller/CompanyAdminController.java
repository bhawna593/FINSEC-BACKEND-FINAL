package com.ds.app.controller;

import com.ds.app.dto.request.GenerateInvitationRequestDTO;
import com.ds.app.dto.request.SetPasswordRequestDTO;
import com.ds.app.dto.response.CompanyAdminResponseDTO;
import com.ds.app.dto.response.InvitationValidationResponseDTO;
import com.ds.app.dto.response.InvitationSummaryDTO;
import com.ds.app.entity.CompanyAdmin;
import com.ds.app.entity.Invitation;
import com.ds.app.entity.MyUserDetails;
import com.ds.app.exception.HrException;
import com.ds.app.service.CompanyAdminService;
import com.ds.app.service.EmailService;
import com.ds.app.service.InvitationService;
import com.ds.app.jwtutil.JWTUtil;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/finsecure")
public class CompanyAdminController {

    @Autowired
    private InvitationService invitationService;

    @Autowired
    private CompanyAdminService companyAdminService;

    @Autowired
    private EmailService emailService;

    @Autowired
    private JWTUtil jwtUtil;

    @Value("${finsecure.frontend.url:http://localhost:5177}")
    private String frontendUrl;

    /**
     * HR endpoint: Generate invitation for company admin registration
     * POST /finsecure/hr/company-admin/invite
     */
    @PreAuthorize("hasAuthority('HR') or hasAuthority('ADMIN')")
    @PostMapping("/hr/company-admin/invite")
    public ResponseEntity<Map<String, Object>> generateInvitation(
            @Valid @RequestBody GenerateInvitationRequestDTO request) {
        
        try {
            // Get logged-in HR user ID
            Long hrUserId = getLoggedInUserId();

            // Generate invitation
            Invitation invitation = invitationService.generateInvitation(
                request.getCompanyId(),
                request.getEmail(),
                hrUserId
            );

            // Construct invitation link
            String invitationLink = frontendUrl + "/accept-invite/" + invitation.getToken();

            // Send invitation email
            emailService.sendInvitationEmail(
                invitation.getEmail(),
                invitation.getCompany().getName(),
                invitationLink
            );

            // In real app, send email with link like:
            // http://frontend.com/accept-invite/{token}
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Invitation sent successfully to " + invitation.getEmail());
            response.put("invitationToken", invitation.getToken());
            response.put("email", invitation.getEmail());
            response.put("companyId", invitation.getCompany().getId());
            response.put("expiresAt", invitation.getExpiresAt());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * Protected endpoint: Company Admin views their company details
     * GET /finsecure/company-admin/company-details
     */
    @PreAuthorize("hasAuthority('COMPANY_ADMIN')")
    @GetMapping("/company-admin/company-details")
    public ResponseEntity<CompanyAdminResponseDTO> getMyCompanyDetails() {
        try {
            Long companyAdminUserId = getLoggedInUserId();
            CompanyAdminResponseDTO response = companyAdminService.getMyCompanyDetails(companyAdminUserId);
            return ResponseEntity.ok(response);
        } catch (HrException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * HR/admin endpoint: View all sent invitations without tokens.
     * GET /finsecure/hr/company-admin/invitations
     */
    @PreAuthorize("hasAuthority('HR') or hasAuthority('ADMIN')")
    @GetMapping("/hr/company-admin/invitations")
    public ResponseEntity<List<InvitationSummaryDTO>> getAllInvitations() {
        try {
            return ResponseEntity.ok(invitationService.getAllInvitationSummaries());
        } catch (HrException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * HR/admin endpoint: View only invitations created by the logged-in user.
     * GET /finsecure/hr/company-admin/my-invitations
     */
    @PreAuthorize("hasAuthority('HR') or hasAuthority('ADMIN')")
    @GetMapping("/hr/company-admin/my-invitations")
    public ResponseEntity<List<InvitationSummaryDTO>> getMyInvitations() {
        try {
            Long hrUserId = getLoggedInUserId();
            return ResponseEntity.ok(invitationService.getInvitationSummariesForCreator(hrUserId));
        } catch (HrException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * HR/admin endpoint: Resend an expired invitation created by the logged-in user.
     * POST /finsecure/hr/company-admin/invitations/{id}/resend
     */
    @PreAuthorize("hasAuthority('HR') or hasAuthority('ADMIN')")
    @PostMapping("/hr/company-admin/invitations/{id}/resend")
    public ResponseEntity<Map<String, Object>> resendInvitation(@PathVariable Long id) {
        try {
            Long hrUserId = getLoggedInUserId();
            Invitation invitation = invitationService.resendInvitation(id, hrUserId);

            String invitationLink = frontendUrl + "/accept-invite/" + invitation.getToken();
            emailService.sendInvitationEmail(
                invitation.getEmail(),
                invitation.getCompany().getName(),
                invitationLink
            );

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Invitation resent successfully to " + invitation.getEmail());
            response.put("invitationId", invitation.getId());
            response.put("email", invitation.getEmail());
            response.put("companyId", invitation.getCompany().getId());
            response.put("expiresAt", invitation.getExpiresAt());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * Company admin endpoint: View sent invitations for the current company.
     * GET /finsecure/company-admin/invitations
     */
    @PreAuthorize("hasAuthority('COMPANY_ADMIN')")
    @GetMapping("/company-admin/invitations")
    public ResponseEntity<List<InvitationSummaryDTO>> getCompanyInvitations() {
        try {
            Long companyAdminUserId = getLoggedInUserId();
            CompanyAdminResponseDTO companyDetails = companyAdminService.getMyCompanyDetails(companyAdminUserId);
            return ResponseEntity.ok(invitationService.getInvitationSummariesForCompany(companyDetails.getCompanyId()));
        } catch (HrException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Get logged-in user ID from security context
     */
    private Long getLoggedInUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        MyUserDetails userDetails = (MyUserDetails) auth.getPrincipal();
        return userDetails.getUser().getUserId();
    }
}
