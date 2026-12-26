package com.jobportal.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

//(job id , candidate id , cover letter)
public record JobApplicationRequest(
		@NotNull
		Long jobId,
		@NotNull
		Long candidateId,
		@NotBlank //checks for white space & length
		String coverLetter) {

}
