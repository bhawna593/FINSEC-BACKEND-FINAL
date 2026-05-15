package com.ds.app.serviceImpl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.ds.app.PermissionSeeder;
import com.ds.app.entity.AppUser;
import com.ds.app.repository.AppUserRepository;

@Service
public class AppUserServiceImpl implements AppUserService{

	@Autowired
	private AppUserRepository appUserRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;
	
	@Autowired private PermissionSeeder permissionSeeder;
	
	@Override
	public AppUser registerAppUser(AppUser user) {
		user.setPassword(passwordEncoder.encode(user.getPassword()));
		
		//Assign default permissions based on role
		user.setPermissions(permissionSeeder.defaultPermissionsFor(user.getRole()));
		AppUser savedUser = appUserRepository.save(user);
		return savedUser;
	}
}
