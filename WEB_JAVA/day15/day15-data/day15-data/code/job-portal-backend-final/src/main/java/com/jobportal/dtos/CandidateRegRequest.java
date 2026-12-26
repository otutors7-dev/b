package com.jobportal.dtos;

import java.time.LocalDate;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CandidateRegRequest(
		@Valid LoginDetailsRequest myDetails,
		@NotBlank
		 String phone,
		 @NotBlank
		 String highestQualification,
		 @NotNull
		Integer totalExperienceInYears,
		 @NotNull
		 LocalDate dob,

		@NotBlank
		 String address,

		 String linkedinUrl
		) {

}
