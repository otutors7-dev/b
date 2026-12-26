package com.jobportal.dtos;

import java.time.LocalDate;

import com.jobportal.entities.ApplicationStatus;

//applied on ,job title , salary , location , application status
public record AppliedJob(
		
		LocalDate appliedOn, 
		String jobTitle,
		Integer salary,
		String location,
		ApplicationStatus status
		) {

}
