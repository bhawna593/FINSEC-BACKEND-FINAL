package com.ds.app.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GenerateInvitationRequestDTO {

    @NotNull(message = "Company ID is required")
    private Long companyId;

    @Email(message = "Valid email is required")
    @NotNull(message = "Email is required")
    private String email;
}
