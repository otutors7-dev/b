package com.jobportal.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jobportal.custom.exceptions.AuthenticationException;
import com.jobportal.custom.exceptions.ResourceAlreadyExistsException;
import com.jobportal.dtos.ApiResponse;
import com.jobportal.dtos.AuthRequest;
import com.jobportal.dtos.AuthResp;
import com.jobportal.dtos.UserRegRequest;
import com.jobportal.entities.User;
import com.jobportal.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import tools.jackson.databind.json.JsonMapper;

@Service // spring bean - B.L
@Transactional(readOnly = true) // automatic tx management - read only
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

	private final UserRepository userRepository;
	private final JsonMapper jsonMapper;

	@Override
	public AuthResp authenticate(AuthRequest request) {
		// 1. invoke repo's method
		// 1. invoke repo's method
		User details = userRepository.findByStatusTrueAndEmailAndPassword(request.email(), request.password())
				.orElseThrow(() -> new AuthenticationException("User unavailable or invalid email or password !!!!"));

		// 2. => successful signin , create resp DTO
		/*
		 * (user id ,name, email , role , message)
		 */
		return new AuthResp(details.getId(), details.getFullName(), details.getEmail(), details.getRole(),
				"Authentication Successful!!!!");
	}

	@Override
	@Transactional
	public ApiResponse signUpUser(UserRegRequest details) {

		//1. validate if the user exists by email ?
		if (userRepository.existsByEmail(details.email())) {
			throw new ResourceAlreadyExistsException("Email Already Exists");
		}
		//2. map DTO -> Entity
		User user = jsonMapper.convertValue(details, User.class);
		User persistentUser = userRepository.save(user);
		return new ApiResponse("Success",
				"candidate registered with ID " + persistentUser.getId());
	}

}
