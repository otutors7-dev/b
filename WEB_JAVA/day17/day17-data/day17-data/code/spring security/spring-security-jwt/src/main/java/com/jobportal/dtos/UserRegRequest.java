package com.jobportal.dtos;

import com.jobportal.entities.Role;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record UserRegRequest(
		@NotBlank String fullName, 
		@NotBlank @Email String email,
		@NotBlank @Pattern(regexp = "^(?=.*\\d)(?=.*[a-z])(?=.*[#@$*]).{5,300}$", message = "Password must contain a digit, lowercase letter and special character") String password,Role role) 
{

}
