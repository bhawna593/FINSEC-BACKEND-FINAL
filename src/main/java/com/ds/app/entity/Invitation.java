package com.ds.app.entity;

import java.time.LocalDateTime;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Invitation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String token; // Unique secure token

    @ManyToOne
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    private String email; // Email of invitee

    @Enumerated(EnumType.STRING)
    private InvitationStatus status = InvitationStatus.PENDING; // PENDING, USED, EXPIRED

    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime expiresAt; // 24 hours from creation
    private LocalDateTime acceptedAt; // When user completed registration

    private String createdByUserId; // HR who created the invitation

    // Convenience method
    public boolean isValid() {
        return status == InvitationStatus.PENDING && LocalDateTime.now().isBefore(expiresAt);
    }

    public enum InvitationStatus {
        PENDING, USED, EXPIRED
    }
}
