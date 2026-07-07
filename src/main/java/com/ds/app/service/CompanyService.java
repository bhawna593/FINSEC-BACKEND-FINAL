package com.ds.app.service;

import com.ds.app.dto.request.CompanyRequestDTO;
import com.ds.app.dto.response.CompanyResponseDTO;
import com.ds.app.dto.response.CompanyWithAdminResponseDTO;
import com.ds.app.entity.Company;
import java.util.List;

public interface CompanyService {

   // CompanyResponseDTO create(CompanyRequestDTO req);

    CompanyResponseDTO update(Long id, CompanyRequestDTO req);

    List<CompanyResponseDTO> getAll();

    CompanyResponseDTO getById(Long id);

    CompanyResponseDTO updateStatus(Long id, String status);

    Company findOrThrow(Long id);

    /**
     * Create a company and invite its admin in one request.
     * @param requestDTO Contains company details and admin email
     * @param hrUserId Id of the HR user initiating the request
     * @return CompanyWithAdminResponseDTO with company and invitation details
     */
    CompanyWithAdminResponseDTO createCompanyAndInviteAdmin(CompanyRequestDTO requestDTO, Long hrUserId);
}

