package com.ds.app.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CompanyAdminResponseDTO {
    private Long userId;
    private String username;
    private String email;
    private Long companyId;
    private String companyName;
    private String companyCode;
    private String role;
}
