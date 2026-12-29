package com.jobportal.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jobportal.entities.User;
import com.jobportal.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;





@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@Slf4j
public class CustomUserDetailsService implements UserDetailsService {
	private final UserRepository userRepository;

	@Override
	public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
		log.info("getting user details by name from DB");
		/*
		 * call repo's method
		 * in case failed - throw UsernameNotFoundException
		 * 
		 */
		User entity=userRepository.findByEmailAndStatusTrue(email)
				.orElseThrow(() -> new UsernameNotFoundException("User by email not found or inactive user !!!"));
		log.info("user by email found {} ",entity);
		
		return new CustomUserDetails(entity);
	}

}
