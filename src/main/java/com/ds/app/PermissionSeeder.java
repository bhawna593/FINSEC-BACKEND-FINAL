package com.ds.app;

import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import com.ds.app.entity.AppUser;
import com.ds.app.entity.Permission;
import com.ds.app.entity.UserRole;
import com.ds.app.repository.AppUserRepository;
import com.ds.app.repository.PermissionRepository;

import jakarta.transaction.Transactional;

@Component
public class PermissionSeeder implements ApplicationRunner {


    @Autowired private PermissionRepository permissionRepo;
    @Autowired private AppUserRepository    appUserRepo;


    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        seedPermission("MANAGE_LEAVE_TYPE");
        seedPermission("APPLY_LEAVE");
        seedPermission("APPROVE_LEAVE");
        seedPermission("VIEW_COMPANY_DETAILS");


        // Assign defaults to any existing users who have no permissions yet
        List<AppUser> users = appUserRepo.findAll();
        for (AppUser user : users) {
            if (user.getPermissions() == null || user.getPermissions().isEmpty()) {
                user.setPermissions(defaultPermissionsFor(user.getRole()));
                appUserRepo.save(user);
            }
        }
    }


    private void seedPermission(String code) {
        if (!permissionRepo.existsByCode(code)) {
            Permission p = new Permission();
            p.setCode(code);
            permissionRepo.save(p);
        }
    }


    // Default permissions per role
    public Set<Permission> defaultPermissionsFor(UserRole role) {
        Set<String> codes = switch (role) {
            case EMPLOYEE -> Set.of("APPLY_LEAVE");
            case MANAGER  -> Set.of("APPLY_LEAVE", "APPROVE_LEAVE");
            case HR       -> Set.of("APPLY_LEAVE", "APPROVE_LEAVE", "MANAGE_LEAVE_TYPE");
            case ADMIN    -> Set.of("APPLY_LEAVE", "APPROVE_LEAVE", "MANAGE_LEAVE_TYPE");
            case COMPANY_ADMIN -> Set.of("VIEW_COMPANY_DETAILS");
            default       -> Set.of();
        };


        return permissionRepo.findByCodeIn(codes);
    }
}

