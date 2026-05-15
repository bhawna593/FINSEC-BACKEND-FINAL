package com.ds.app.controller;

import java.util.*;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ds.app.entity.AppUser;
import com.ds.app.entity.Permission;
import com.ds.app.exception.HrException;
import com.ds.app.repository.AppUserRepository;
import com.ds.app.repository.PermissionRepository;

import jakarta.transaction.Transactional;

@RestController
@RequestMapping("/finsecure/admin")
public class AdminController {
	
	
	@Autowired private AppUserRepository appUserRepo;
	@Autowired private PermissionRepository permissionRepo;
	
	

//	@GetMapping("/test")
//	public ResponseEntity<String> test(){
//		return new ResponseEntity<String>("successfuly accessing admin controller",HttpStatus.OK);
//	}
	
	
	@PreAuthorize("hasAuthority('ADMIN')")
	@GetMapping("/users/permissions")
	public ResponseEntity<List<Map<String,Object>>> getAllUserPermissions(){
		List<AppUser> users= appUserRepo.findAll();
		
		


	        List<Map<String, Object>> result = users.stream().map(u -> {
	            Map<String, Object> row = new LinkedHashMap<>();
	            row.put("userId",      u.getUserId());
	            row.put("username",    u.getUsername());
	            row.put("role",        u.getRole().name());
	            row.put("permissions", u.getPermissions()
	                                    .stream()
	                                    .map(Permission::getCode)
	                                    .collect(Collectors.toSet()));
	            return row;
	        }).toList();
	        
	        return ResponseEntity.ok(result);
	    }


	    // GET one user's permissions
	    @PreAuthorize("hasAuthority('ADMIN')")
	    @GetMapping("/users/{userId}/permissions")
	    public ResponseEntity<Map<String, Object>> getUserPermissions(@PathVariable Long userId) {


	        AppUser user = appUserRepo.findById(userId)
	            .orElseThrow(() -> new HrException("User not found"));


	        Map<String, Object> result = new LinkedHashMap<>();
	        result.put("userId",      user.getUserId());
	        result.put("username",    user.getUsername());
	        result.put("role",        user.getRole().name());
	        result.put("permissions", user.getPermissions()
	                                      .stream()
	                                      .map(Permission::getCode)
	                                      .collect(Collectors.toSet()));
	        return ResponseEntity.ok(result);
	    }


	    // PUT — replace this user's entire permission set
	    // Body: ["APPLY_LEAVE", "MANAGE_LEAVE_TYPE"]
	    @PreAuthorize("hasAuthority('ADMIN')")
	    @PutMapping("/users/{userId}/permissions")
	    @Transactional
	    public ResponseEntity<String> updateUserPermissions(
	            @PathVariable Long userId,
	            @RequestBody Set<String> permissionCodes) {


	        AppUser user = appUserRepo.findById(userId)
	            .orElseThrow(() -> new HrException("User not found"));


	        Set<Permission> permissions = permissionRepo.findByCodeIn(permissionCodes);
	        user.setPermissions(permissions);
	        appUserRepo.save(user);


	        return ResponseEntity.ok(
	            "Permissions updated for " + user.getUsername() +
	            ". They will see changes on next login."
	        );


		
		
	}
}
