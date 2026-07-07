package com.ds.app.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.ds.app.dto.AcceptInvitationRequestDTO;
import com.ds.app.dto.response.InvitationValidationResponseDTO;
import com.ds.app.dto.response.CompanyAdminRegistrationResponseDTO;
import com.ds.app.service.InvitationService;
import com.ds.app.service.CompanyAdminService;
import com.ds.app.entity.Invitation;
import com.ds.app.exception.HrException;

import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.Map;

/**
 * Public endpoints for invitation validation and acceptance
 * Allows users to validate and accept invitation links without authentication
 */
@RestController
@RequestMapping("/finsecure/public/invitation")
@CrossOrigin(origins = "http://localhost:5177")
public class PublicInvitationController {

    @Autowired
    private InvitationService invitationService;

    @Autowired
    private CompanyAdminService companyAdminService;

    /**
     * Validate an invitation token
     */
    @GetMapping("/validate/{token}")
    public ResponseEntity<InvitationValidationResponseDTO> validateInvitation(
            @PathVariable String token) {

        Invitation invitation = invitationService.getInvitationByToken(token);

        if (invitation == null) {
            throw new HrException("Invitation not found");
        }

        if (!invitationService.isInvitationValid(invitation)) {
            throw new HrException("Invitation has expired or already been used");
        }

        InvitationValidationResponseDTO response = new InvitationValidationResponseDTO();
        response.setValid(true);
        response.setInvitationId(invitation.getId());
        response.setEmail(invitation.getEmail());
        response.setCompanyId(invitation.getCompany().getId());
        response.setCompanyName(invitation.getCompany().getName());
        response.setExpiresAt(invitation.getExpiresAt());
        response.setToken(token);

        return ResponseEntity.ok(response);
    }

    /**
     * Accept invitation and create admin
     */
    @PostMapping("/accept")
    public ResponseEntity<CompanyAdminRegistrationResponseDTO> acceptInvitation(
            @Valid @RequestBody AcceptInvitationRequestDTO requestDTO) {

        Invitation invitation = invitationService.getInvitationByToken(
                requestDTO.getInvitationToken()
        );

        if (invitation == null) {
            throw new HrException("Invitation not found");
        }

        if (!invitationService.isInvitationValid(invitation)) {
            throw new HrException("Invitation has expired or already been used");
        }

        CompanyAdminRegistrationResponseDTO response =
            companyAdminService.createCompanyAdminFromInvitation(
                invitation,
                requestDTO.getUsername(),
                requestDTO.getPassword()
            );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Health check
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("message", "Public invitation service is running");
        return ResponseEntity.ok(response);
    }
}