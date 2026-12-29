package com.jobportal.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jobportal.dtos.AuthRequest;
import com.jobportal.dtos.UserRegRequest;
import com.jobportal.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController @RequestMapping("/users")
@RequiredArgsConstructor

public class UserController {
	// Dependency
	private final UserService userService;

	

	/*
	 * Desc - User Registration
	 * URI - /users 
	 * Method - POST 
	 * Payload - request body (full name ,email , pwd, role) 
	 * Successful Response - SC 201  
	 * Error Resp - SC 400 | 409 
	 */
	@PostMapping("/signup")
	public ResponseEntity<?> registerUser(@RequestBody @Valid UserRegRequest request) {
		System.out.println("in add user " + request);
		
			return ResponseEntity.status(HttpStatus.CREATED) // SC 201
					.body(userService.signUpUser(request));
		
	}
	
	/*
	 * Desc - User login 
	 * URL - http://host:port/users/signin 
	 * Method - POST 
	 * Eg .
	 * Candidate | Company | Admin Logs in 
	 * Payload - email , password (Auth Request DTO) 
	 * Success Resp -SC 200 Auth Resp DTO (user id ,name, email , role ,
	 * message) 
	 * Failure Resp - SC 401 ApiResp DTO(status : failure , timestamp ,
	 * message)
	 */
//	@PostMapping("/signin")
//	public ResponseEntity<?> userSignIn(@RequestBody @Valid  AuthRequest request)
//	{
//		System.out.println("in sign in "+request);
//		
//			return ResponseEntity.ok(
//					userService.authenticate(request));
//
//	}

	

}
