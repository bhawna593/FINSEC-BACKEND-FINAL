package com.ds.app.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CompanyWithAdminResponseDTO {
    
    // Company Details
    private Long companyId;
    private String companyName;
    private String companyCode;
    private Boolean restrictsInvestment;
    private String companyStatus;
    
    // Company Admin Invitation Details
    private String adminEmail;
    
    private String invitationToken;
    private LocalDateTime invitationExpiresAt;
    
    // Status Messages
    private String message;
    private Boolean hasInvitation;
}
