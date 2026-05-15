package com.ds.app.controller;

import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ds.app.dto.AppUserRequestBodyDTO;
import com.ds.app.dto.JWTResponseDTO;
import com.ds.app.dto.SignUpUserResponseDTO;
import com.ds.app.entity.AppUser;
import com.ds.app.entity.MyUserDetails;
import com.ds.app.entity.Permission;
import com.ds.app.jwtutil.JWTUtil;
import com.ds.app.serviceImpl.AppUserService;

@RestController
@RequestMapping("/finsecure/public")
public class CommonController {
	
	@Autowired
	private AppUserService appUserService;
	
	@Autowired
	AuthenticationManager authenticationManager;
	
	@Autowired
	JWTUtil jwtUtil;
	
	@PostMapping("/signup")
	public ResponseEntity<SignUpUserResponseDTO> registerUser(@RequestBody AppUser user){
		AppUser savedUser = appUserService.registerAppUser(user);
		SignUpUserResponseDTO dto = new SignUpUserResponseDTO(savedUser.getUsername(),savedUser.getRole());
		
		return new ResponseEntity<SignUpUserResponseDTO>(dto,HttpStatus.OK);
	} 
	
	@PostMapping("/login")
	public ResponseEntity<JWTResponseDTO> loginUser(@RequestBody AppUserRequestBodyDTO appUserRequestBodyDto) throws Exception{
		String username = appUserRequestBodyDto.getUsername();
		String password = appUserRequestBodyDto.getPassword();
		try {	
			Authentication authentication =  authenticationManager.authenticate(
					new UsernamePasswordAuthenticationToken(username, password));
			
			System.out.println("Username password authenticated");
			System.err.println("user with username loaded");
			String token = jwtUtil.generateToken(username);
			
			boolean isValid = token!=null?true:false;
			
			
			
			//pull the user out of principal
			MyUserDetails userDetails=(MyUserDetails)authentication.getPrincipal();
			AppUser user=userDetails.getUser();
			
			//Map Permission -> set of codes
			Set <String> permissionCodes = user.getPermissions().stream()
					.map(Permission::getCode)
					.collect(Collectors.toSet());
			
			
			   JWTResponseDTO jwtResponseDto = JWTResponseDTO.builder()
			            .token(token)
			            .username(username)
			            .isValid(isValid)
			            .role(user.getRole().name())
			            .permissions(permissionCodes)
			            .build();

			
			return new ResponseEntity<JWTResponseDTO>(jwtResponseDto,HttpStatus.OK);
		}
		catch(Exception e) {
			throw e;
		}
	}
}
