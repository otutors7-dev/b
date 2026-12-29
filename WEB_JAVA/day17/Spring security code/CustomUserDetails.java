package com.jobportal.security;

import java.util.Collection;
import java.util.List;

import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.jobportal.entities.User;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public class CustomUserDetails implements UserDetails {
	private final User userEntity;

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		// fill up collection of GrantedAuthority for current user
		return List.of(new SimpleGrantedAuthority(userEntity.getRole().name()));
	}

	@Override
	public  String getPassword() {
		// TODO Auto-generated method stub
		return userEntity.getPassword();//lifted from DB -> encoded pwd
	}

	@Override
	public String getUsername() {
		// TODO Auto-generated method stub
		return userEntity.getEmail();
	}

	
	

}
