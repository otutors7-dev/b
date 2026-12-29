package com.jobportal.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jobportal.custom.exceptions.AuthenticationException;
import com.jobportal.custom.exceptions.ResourceAlreadyExistsException;
import com.jobportal.dtos.ApiResponse;
import com.jobportal.dtos.AuthRequest;
import com.jobportal.dtos.AuthResp;
import com.jobportal.dtos.UserRegRequest;
import com.jobportal.entities.Role;
import com.jobportal.entities.User;
import com.jobportal.repository.UserRepository;
import com.jobportal.security.CustomUserDetails;
import com.jobportal.security.JwtUtils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.json.JsonMapper;

@Service // spring bean - B.L
@Transactional(readOnly = true) // automatic tx management - read only
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

	private final UserRepository userRepository;
	private final JsonMapper jsonMapper;
	private final PasswordEncoder encoder;
	private final AuthenticationManager authenticationManager;
	private final JwtUtils jwtUtils;

	

	@Override
	@Transactional
	public ApiResponse signUpUser(UserRegRequest details) {

		//1. validate if the user exists by email ?
		if (userRepository.existsByEmail(details.email())) {
			throw new ResourceAlreadyExistsException("Email Already Exists");
		}
		//2. map DTO -> Entity
		User user = jsonMapper.convertValue(details, User.class);
		//encode password
		user.setPassword(encoder.encode(user.getPassword()));
		User persistentUser = userRepository.save(user);
		return new ApiResponse("Success",
				"candidate registered with ID " + persistentUser.getId());
	}



	@Override
	public AuthResp authenticate(AuthRequest request) {
		/*
		 * 1. Create Authentication token
		 * public UsernamePasswordAuthenticationToken(Object username|em,Object password)
		 */
		UsernamePasswordAuthenticationToken authToken=new UsernamePasswordAuthenticationToken(request.email(),request.password());
		log.info("created auth token i/p in user service {} ",authToken.isAuthenticated());//false
		
		/*
		 * 2. Invoke AuthMgr's authenticate method
		 * -> AuthenticationMgr -> supports ->AuthProvider
		 * -> DaoAuthProvider(DAP)
		 * -> AuthenticationMgr -> authenticate
		 * -> DAP -> invokes UserDetailsService 's 
		 *  - loadUserByUsername
		 */
		Authentication fullyAuthenticated = authenticationManager.authenticate(authToken);
		/*
		 * 3 . => authentication successful
		 * Create signed JWT send it to client
		 */
		
		log.info("successful auth {} {} ",fullyAuthenticated.isAuthenticated(),fullyAuthenticated.getPrincipal().getClass());//true CustomUserDetails.class
		User entity=((CustomUserDetails)fullyAuthenticated.getPrincipal()).getUserEntity();
		//Long userId, String fullName, String email, Role role, String jwts
			return new AuthResp(entity.getId(),entity.getFullName(),entity.getEmail(),entity.getRole(),jwtUtils.generateJwt(entity));
	}
	
	

}
