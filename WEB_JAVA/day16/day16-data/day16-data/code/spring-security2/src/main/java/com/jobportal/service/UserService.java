package com.jobportal.service;

import com.jobportal.dtos.ApiResponse;
import com.jobportal.dtos.UserRegRequest;

public interface UserService {

	ApiResponse signUpUser(UserRegRequest details);

	

}
