
package com.ds.app.serviceImpl;

import com.ds.app.dto.request.CompanyRequestDTO;
import com.ds.app.dto.response.CompanyResponseDTO;
import com.ds.app.dto.response.CompanyWithAdminResponseDTO;
import com.ds.app.entity.Company;
import com.ds.app.entity.Invitation;
import com.ds.app.exception.HrDuplicateResourceException;
import com.ds.app.exception.HrException;
import com.ds.app.exception.HrResourceNotFoundException;
import com.ds.app.repository.CompanyRepository;
import com.ds.app.service.CompanyService;
import com.ds.app.service.InvitationService;
import com.ds.app.service.EmailService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Value;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CompanyServiceImpl implements CompanyService {

    @Autowired private CompanyRepository companyRepo;
    @Autowired private InvitationService invitationService;
    @Autowired private EmailService emailService;
    @Value("${finsecure.frontend.url:http://localhost:5177}")
    private String frontendUrl;

    
    //  entity → response DTO---------
    
    public CompanyResponseDTO toResponse(Company c) {
        CompanyResponseDTO res = new CompanyResponseDTO();
        res.setId(c.getId());
        res.setName(c.getName());
        res.setCode(c.getCode());
        res.setRestrictsInvestment(c.getRestrictsInvestment());
        res.setStatus(c.getStatus());
        return res;
    }

    /**
     * Create a company and invite its admin in one request.
     * Used only by authenticated HR/Admin flows.
     */
    @Override
    @Transactional
    public CompanyWithAdminResponseDTO createCompanyAndInviteAdmin(CompanyRequestDTO req, Long hrUserId) {
        if (companyRepo.existsByCode(req.getCode()))
            throw new HrDuplicateResourceException("Company","Code",req.getCode());

     

        // Create company
        Company company = new Company();
        company.setName(req.getName());
        company.setCode(req.getCode());
        company.setRestrictsInvestment(req.getRestrictsInvestment() != null
                ? req.getRestrictsInvestment() : false);
        company.setStatus(req.getStatus() != null ? req.getStatus() : "ACTIVE");

        Company savedCompany = companyRepo.save(company);

        // Generate invitation for company admin
        Invitation invitation = invitationService.generateInvitation(
            savedCompany.getId(),
            req.getAdminEmail(),
            hrUserId
        );

        // Send invitation email using configurable frontend URL
        String invitationLink = frontendUrl + "/accept-invite/" + invitation.getToken();
        emailService.sendInvitationEmail(
            invitation.getEmail(),
            savedCompany.getName(),
            invitationLink
        );

        // Build combined response
        CompanyWithAdminResponseDTO response = new CompanyWithAdminResponseDTO();
        response.setCompanyId(savedCompany.getId());
        response.setCompanyName(savedCompany.getName());
        response.setCompanyCode(savedCompany.getCode());
        response.setRestrictsInvestment(savedCompany.getRestrictsInvestment());
        response.setCompanyStatus(savedCompany.getStatus());
        
        response.setAdminEmail(req.getAdminEmail());
      
        response.setInvitationToken(invitation.getToken());
        response.setInvitationExpiresAt(invitation.getExpiresAt());
        
        response.setHasInvitation(true);
        response.setMessage("Company and admin invitation created successfully. Email sent to " + req.getAdminEmail());

        return response;
    }

    //update-----------------
    @Override
    public CompanyResponseDTO update(Long id, CompanyRequestDTO req) {
        Company company = findOrThrow(id);
        if (req.getName()               != null) company.setName(req.getName());
        if (req.getCode()               != null) company.setCode(req.getCode());
        if (req.getRestrictsInvestment() != null) company.setRestrictsInvestment(req.getRestrictsInvestment());
        if (req.getStatus()             != null) company.setStatus(req.getStatus());
        return toResponse(companyRepo.save(company));
    }

    // ---- get all ---------------------
    @Override
    public List<CompanyResponseDTO> getAll() {
        return companyRepo.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // ---- get by id -----------------------
    @Override
    public CompanyResponseDTO getById(Long id) {
        return toResponse(findOrThrow(id));
    }

    
    //update status-------------------------------
    @Override
    public CompanyResponseDTO updateStatus(Long id, String status) {
        if (!status.equals("ACTIVE") && !status.equals("INACTIVE"))
            throw new HrException("Status must be ACTIVE or INACTIVE");
        Company company = findOrThrow(id);
        company.setStatus(status);
        return toResponse(companyRepo.save(company));
    }

    // ---- internal helper — returns raw entity for other services ------------─
    @Override
    public Company findOrThrow(Long id) {
        return companyRepo.findById(id)
                .orElseThrow(() -> new HrResourceNotFoundException("Company " , id));
    }
}

