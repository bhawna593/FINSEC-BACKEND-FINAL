package com.ds.app.service;

import com.ds.app.dto.response.CompanyAdminResponseDTO;
import com.ds.app.dto.response.CompanyAdminRegistrationResponseDTO;
import com.ds.app.entity.CompanyAdmin;
import com.ds.app.entity.Invitation;

public interface CompanyAdminService {

    /**
     * Create company admin from invitation object with username and password
     * Used for public invitation acceptance
     */
    CompanyAdminRegistrationResponseDTO createCompanyAdminFromInvitation(Invitation invitation, String username, String password);

    /**
     * Get company admin by user ID
     */
    CompanyAdminResponseDTO getCompanyAdminById(Long userId);

    /**
     * Get company admin by username
     */
    CompanyAdmin findByUsername(String username);

    /**
     * Get company admin details for their company
     */
    CompanyAdminResponseDTO getMyCompanyDetails(Long companyAdminUserId);
}
