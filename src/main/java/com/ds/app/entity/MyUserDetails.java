package com.ds.app.entity;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

public class MyUserDetails implements UserDetails{

	private AppUser user;

	public MyUserDetails(AppUser user) {
		super();
		this.user = user;
	}
	public AppUser getUser()
	{
		return this.user;
	}

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		List<GrantedAuthority> authorities = (user.getPermissions() == null
				? Collections.<Permission>emptySet()
				: user.getPermissions())
				.stream()
				.map(Permission::getCode)
				.filter(Objects::nonNull)
				.map(String::trim)
				.filter(code -> !code.isEmpty())
				.map(SimpleGrantedAuthority::new)
				.collect(Collectors.toList());

		if (user.getRole() != null) {
			authorities.add(new SimpleGrantedAuthority(user.getRole().toString()));
		}

		return authorities;
	}

	@Override
	public String getPassword() {
		return user.getPassword();
	}

	@Override
	public String getUsername() {
		return user.getUsername();
	}

	@Override
	public boolean isAccountNonExpired() {
		return true;
	}

	@Override
	public boolean isAccountNonLocked() {
		return true;
	}

	@Override
	public boolean isCredentialsNonExpired() {
		return true;
	}

	@Override
	public boolean isEnabled() {
		return true;
	}
	
	
}
