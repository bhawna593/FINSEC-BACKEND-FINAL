package com.ds.app.service;

import com.ds.app.dto.response.InvitationValidationResponseDTO;
import com.ds.app.dto.response.InvitationSummaryDTO;
import com.ds.app.entity.Invitation;
import com.ds.app.entity.Invitation.InvitationStatus;

import java.util.List;

public interface InvitationService {
    
    /**
     * Generate a new invitation token for an email and company
     */
    Invitation generateInvitation(Long companyId, String email, Long hrUserId);

    /**
     * Validate an invitation token and get company details
     */
    InvitationValidationResponseDTO validateInvitation(String token);

    /**
     * Find invitation by token
     */
    Invitation findByToken(String token);

    /**
     * Get invitation by token (returns null if not found instead of throwing exception)
     */
    Invitation getInvitationByToken(String token);

    /**
     * Check if an invitation is valid (not expired and status is PENDING)
     */
    boolean isInvitationValid(Invitation invitation);

    /**
     * Mark invitation as used
     */
    void markAsUsed(String token);

    /**
     * Mark invitation as used by ID
     */
    void markInvitationAsUsed(Long invitationId);

    /**
     * Find by token and status
     */
    Invitation findByTokenAndStatus(String token, InvitationStatus status);

    /**
     * Get all invitations in newest-first order.
     */
    List<InvitationSummaryDTO> getAllInvitationSummaries();

    /**
     * Get invitations for a specific company in newest-first order.
     */
    List<InvitationSummaryDTO> getInvitationSummariesForCompany(Long companyId);

    /**
     * Get invitations created by a specific HR/admin user in newest-first order.
     */
    List<InvitationSummaryDTO> getInvitationSummariesForCreator(Long createdByUserId);

    /**
     * Resend an expired invitation by creating a fresh token for the same company and email.
     */
    Invitation resendInvitation(Long invitationId, Long createdByUserId);
}
