package com.jobportal.service;

import java.util.List;

import com.jobportal.entities.LoginDetails;

public interface UserService {
	List<LoginDetails> getAllUsers();
	//soft delete user details by id
	String softDeleteUserDetailsById(Long userId);
	String signUpCandidate(LoginDetails details);
	//get existing user details by id
	LoginDetails getUserDetailsById(Long userId);
	
	String updateUserDetails(Long userId, LoginDetails details);
	void deleteUser(Long userId);
}
