package com.jobportal.service;

import com.jobportal.dtos.ApiResponse;
import com.jobportal.dtos.AuthRequest;
import com.jobportal.dtos.AuthResp;
import com.jobportal.dtos.UserRegRequest;

public interface UserService {

	ApiResponse signUpUser(UserRegRequest details);

	// add a method for user authentication
	AuthResp authenticate(AuthRequest request);

}
