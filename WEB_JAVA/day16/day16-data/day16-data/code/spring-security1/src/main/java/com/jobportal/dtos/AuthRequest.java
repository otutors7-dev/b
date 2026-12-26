package com.jobportal.dtos;

import com.jobportal.entities.Role;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record AuthRequest(
		@NotBlank(message = "Email is required ")
		@Email(message = "Invalid email format")
		String email,
		@NotBlank
		@Pattern(
		        regexp = "^(?=.*\\d)(?=.*[a-z])(?=.*[#@$*]).{5,300}$",
		        message = "Password must contain a digit, lowercase letter and special character"
		    )
		String password
		) {

}
