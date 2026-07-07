package com.ds.app.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class InvitationValidationResponseDTO {
    private boolean valid;
    private Long invitationId;
    private String token;
    private String email;
    private Long companyId;
    private String companyName;
    private String companyCode;
    private Boolean restrictsInvestment;
    private String companyStatus;
    private LocalDateTime expiresAt;
    private String message;
}
