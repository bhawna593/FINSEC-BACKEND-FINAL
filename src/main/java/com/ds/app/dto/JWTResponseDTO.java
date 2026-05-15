package com.ds.app.dto;

import java.util.Set;

import com.ds.app.entity.UserRole;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class JWTResponseDTO {

	private String token;
	private String username;
	private boolean isValid;
	private String role;
	private Set<String> permissions;
}
