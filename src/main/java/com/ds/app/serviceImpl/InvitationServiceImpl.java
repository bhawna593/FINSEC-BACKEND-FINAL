package com.ds.app.serviceImpl;

import com.ds.app.dto.response.InvitationValidationResponseDTO;
import com.ds.app.dto.response.InvitationSummaryDTO;
import com.ds.app.entity.Company;
import com.ds.app.entity.Invitation;
import com.ds.app.entity.Invitation.InvitationStatus;
import com.ds.app.exception.HrException;
import com.ds.app.repository.CompanyRepository;
import com.ds.app.repository.InvitationRepository;
import com.ds.app.service.InvitationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class InvitationServiceImpl implements InvitationService {

    @Autowired
    private InvitationRepository invitationRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Override
    public Invitation generateInvitation(Long companyId, String email, Long hrUserId) {
        Company company = companyRepository.findById(companyId)
            .orElseThrow(() -> new HrException("Company not found with ID: " + companyId));

        Invitation invitation = new Invitation();
        invitation.setToken(generateSecureToken());
        invitation.setCompany(company);
        invitation.setEmail(email);
        invitation.setStatus(InvitationStatus.PENDING);
        invitation.setCreatedAt(LocalDateTime.now());
        // Token expires in 24 hours
        invitation.setExpiresAt(LocalDateTime.now().plusHours(24));
        invitation.setCreatedByUserId(String.valueOf(hrUserId));

        return invitationRepository.save(invitation);
    }

    @Override
    public InvitationValidationResponseDTO validateInvitation(String token) {
        Invitation invitation = findByTokenAndStatus(token, InvitationStatus.PENDING);
        invitation = markExpiredIfNeeded(invitation);
        
        if (invitation == null || !invitation.isValid()) {
            throw new HrException("Invalid or expired invitation token");
        }

        Company company = invitation.getCompany();
        InvitationValidationResponseDTO response = new InvitationValidationResponseDTO();
        response.setToken(token);
        response.setEmail(invitation.getEmail());
        response.setCompanyId(company.getId());
        response.setCompanyName(company.getName());
        response.setCompanyCode(company.getCode());
        response.setRestrictsInvestment(company.getRestrictsInvestment());
        response.setCompanyStatus(company.getStatus());
        response.setMessage("Invitation is valid. Please set your credentials to complete registration.");

        return response;
    }

    @Override
    public Invitation findByToken(String token) {
        Invitation invitation = invitationRepository.findByToken(token)
            .orElseThrow(() -> new HrException("Invitation token not found"));
        return markExpiredIfNeeded(invitation);
    }

    @Override
    public Invitation getInvitationByToken(String token) {
        Invitation invitation = invitationRepository.findByToken(token).orElse(null);
        return markExpiredIfNeeded(invitation);
    }

    @Override
    public boolean isInvitationValid(Invitation invitation) {
        if (invitation == null) {
            return false;
        }
        markExpiredIfNeeded(invitation);
        return invitation.isValid() && invitation.getStatus() == InvitationStatus.PENDING;
    }

    @Override
    public Invitation findByTokenAndStatus(String token, InvitationStatus status) {
        Invitation invitation = invitationRepository.findByTokenAndStatus(token, status)
            .orElse(null);
        return markExpiredIfNeeded(invitation);
    }

    @Override
    public List<InvitationSummaryDTO> getAllInvitationSummaries() {
        return invitationRepository.findAllByOrderByCreatedAtDesc()
            .stream()
            .map(this::markExpiredIfNeeded)
            
            .map(this::toSummaryDTO)
            .collect(Collectors.toList());
    }

    @Override
    public List<InvitationSummaryDTO> getInvitationSummariesForCompany(Long companyId) {
        Company company = companyRepository.findById(companyId)
            .orElseThrow(() -> new HrException("Company not found with ID: " + companyId));
        return invitationRepository.findByCompanyOrderByCreatedAtDesc(company)
            .stream()
            .map(this::markExpiredIfNeeded)
            .map(this::toSummaryDTO)
            .collect(Collectors.toList());
    }

    @Override
    public List<InvitationSummaryDTO> getInvitationSummariesForCreator(Long createdByUserId) {
        return invitationRepository.findByCreatedByUserIdOrderByCreatedAtDesc(String.valueOf(createdByUserId))
            .stream()
            .map(this::markExpiredIfNeeded)
            .map(this::toSummaryDTO)
            .collect(Collectors.toList());
    }

    @Override
    public Invitation resendInvitation(Long invitationId, Long createdByUserId) {
        Invitation existing = invitationRepository.findByIdAndCreatedByUserId(invitationId, String.valueOf(createdByUserId))
            .orElseThrow(() -> new HrException("Invitation not found or you do not own this invitation"));

        existing = markExpiredIfNeeded(existing);

        if (existing.getStatus() == InvitationStatus.USED) {
            throw new HrException("Used invitations cannot be resent");
        }

        if (existing.isValid()) {
            throw new HrException("Invitation is still active and cannot be resent yet");
        }

        existing.setStatus(InvitationStatus.EXPIRED);
        invitationRepository.save(existing);

        return generateInvitation(
            existing.getCompany().getId(),
            existing.getEmail(),
            createdByUserId
        );
    }

    @Override
    public void markAsUsed(String token) {
        Invitation invitation = findByToken(token);
        invitation.setStatus(InvitationStatus.USED);
        invitation.setAcceptedAt(LocalDateTime.now());
        invitationRepository.save(invitation);
    }

    @Override
    public void markInvitationAsUsed(Long invitationId) {
        Invitation invitation = invitationRepository.findById(invitationId)
            .orElseThrow(() -> new HrException("Invitation not found with ID: " + invitationId));
        invitation.setStatus(InvitationStatus.USED);
        invitation.setAcceptedAt(LocalDateTime.now());
        invitationRepository.save(invitation);
    }

    /**
     * Generate a secure random token
     */
    private String generateSecureToken() {
        return UUID.randomUUID().toString();
    }

    private Invitation markExpiredIfNeeded(Invitation invitation) {
        if (invitation == null) {
            return null;
        }

        if (invitation.getStatus() == InvitationStatus.PENDING
                && invitation.getExpiresAt() != null
                && LocalDateTime.now().isAfter(invitation.getExpiresAt())) {
            invitation.setStatus(InvitationStatus.EXPIRED);
            invitationRepository.save(invitation);
        }

        return invitation;
    }

    private InvitationSummaryDTO toSummaryDTO(Invitation invitation) {
        InvitationSummaryDTO dto = new InvitationSummaryDTO();
        dto.setInvitationId(invitation.getId());
        dto.setEmail(invitation.getEmail());
        dto.setCompanyId(invitation.getCompany() != null ? invitation.getCompany().getId() : null);
        dto.setCompanyName(invitation.getCompany() != null ? invitation.getCompany().getName() : null);
        dto.setStatus(resolveDisplayStatus(invitation));
        dto.setCreatedAt(invitation.getCreatedAt());
        dto.setExpiresAt(invitation.getExpiresAt());
        dto.setAcceptedAt(invitation.getAcceptedAt());
        dto.setCreatedByUserId(invitation.getCreatedByUserId());
        dto.setValid(invitation.isValid());
        return dto;
    }

    private String resolveDisplayStatus(Invitation invitation) {
        if (invitation == null) {
            return null;
        }
        if (invitation.getStatus() == InvitationStatus.USED) {
            return InvitationStatus.USED.name();
        }
        if (!invitation.isValid()) {
            return InvitationStatus.EXPIRED.name();
        }
        return InvitationStatus.PENDING.name();
    }
}
