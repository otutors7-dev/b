package com.jobportal.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jobportal.entities.User;
import com.jobportal.repository.UserRepository;

import lombok.RequiredArgsConstructor;





@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
	private final UserRepository userRepository;

	@Override
	public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
		User entity=userRepository.findByEmailAndStatusTrue(email)
				.orElseThrow(() -> new UsernameNotFoundException("User by email doesn't exist!!!"));
		//=> success(username found ) map -> user entity -> UserDetails object
		return new CustomUserDetails(entity);
	}

}
