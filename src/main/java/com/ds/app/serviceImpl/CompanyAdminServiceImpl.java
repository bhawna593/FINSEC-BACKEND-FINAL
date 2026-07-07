package com.ds.app.serviceImpl;

import com.ds.app.PermissionSeeder;
import com.ds.app.dto.response.CompanyAdminRegistrationResponseDTO;
import com.ds.app.dto.response.CompanyAdminResponseDTO;
import com.ds.app.entity.CompanyAdmin;
import com.ds.app.entity.Invitation;
import com.ds.app.entity.UserRole;
import com.ds.app.exception.HrException;
import com.ds.app.jwtutil.JWTUtil;
import com.ds.app.repository.AppUserRepository;
import com.ds.app.repository.CompanyAdminRepository;
import com.ds.app.service.CompanyAdminService;
import com.ds.app.service.InvitationService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class CompanyAdminServiceImpl implements CompanyAdminService {

    @Autowired
    private CompanyAdminRepository companyAdminRepository;

    @Autowired
    private AppUserRepository appUserRepository;

    @Autowired
    private InvitationService invitationService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private PermissionSeeder permissionSeeder;

    @Autowired
    private JWTUtil jwtUtil;

    @Override
    @Transactional
    public CompanyAdminRegistrationResponseDTO createCompanyAdminFromInvitation(Invitation invitation, String username, String password) {
        if (invitation == null) {
            throw new HrException("Invitation not found");
        }

        if (!invitation.isValid() || invitation.getStatus() != Invitation.InvitationStatus.PENDING) {
            throw new HrException("Invitation is no longer valid");
        }

        if (appUserRepository.existsByUsername(username)) {
            throw new HrException("Username already exists. Please choose a different username.");
        }

        CompanyAdmin companyAdmin = new CompanyAdmin();
        companyAdmin.setUsername(username);
        companyAdmin.setPassword(passwordEncoder.encode(password));
        companyAdmin.setEmail(invitation.getEmail());
        companyAdmin.setCompany(invitation.getCompany());
        companyAdmin.setRole(UserRole.COMPANY_ADMIN);
        companyAdmin.setIsAccountLocked(false);
        companyAdmin.setFailedLoginAttemptsCount(0);
        companyAdmin.setPermissions(permissionSeeder.defaultPermissionsFor(UserRole.COMPANY_ADMIN));

        CompanyAdmin savedAdmin = companyAdminRepository.save(companyAdmin);

        invitationService.markInvitationAsUsed(invitation.getId());

        String jwtToken = jwtUtil.generateToken(savedAdmin.getUsername(), savedAdmin.getRole().toString());

        CompanyAdminRegistrationResponseDTO response = new CompanyAdminRegistrationResponseDTO();
        response.setSuccess(true);
        response.setAdminId(savedAdmin.getUserId());
        response.setAdminEmail(savedAdmin.getEmail());
        response.setUsername(savedAdmin.getUsername());
        response.setCompanyId(savedAdmin.getCompany().getId());
        response.setCompanyName(savedAdmin.getCompany().getName());
        response.setJwtToken(jwtToken);
        response.setMessage("Company admin account created successfully. You can now login with your credentials.");

        return response;
    }

    @Override
    public CompanyAdminResponseDTO getCompanyAdminById(Long userId) {
        CompanyAdmin admin = companyAdminRepository.findById(userId)
            .orElseThrow(() -> new HrException("Company Admin not found with ID: " + userId));

        return toResponse(admin);
    }

    @Override
    public CompanyAdmin findByUsername(String username) {
        return companyAdminRepository.findByUsername(username)
            .orElseThrow(() -> new HrException("Company Admin not found with username: " + username));
    }

    @Override
    public CompanyAdminResponseDTO getMyCompanyDetails(Long companyAdminUserId) {
        CompanyAdmin admin = companyAdminRepository.findById(companyAdminUserId)
            .orElseThrow(() -> new HrException("Company Admin not found"));

        return toResponse(admin);
    }

    private CompanyAdminResponseDTO toResponse(CompanyAdmin admin) {
        CompanyAdminResponseDTO response = new CompanyAdminResponseDTO();
        response.setUserId(admin.getUserId());
        response.setUsername(admin.getUsername());
        response.setEmail(admin.getEmail());
        response.setCompanyId(admin.getCompany().getId());
        response.setCompanyName(admin.getCompany().getName());
        response.setCompanyCode(admin.getCompany().getCode());
        response.setRole(admin.getRole().toString());
        return response;
    }
}
