package com.jobportal.dtos;

import com.jobportal.entities.JobType;

/*
 *  Available Jobs
 * job id , job type , salary	, required experience in years , company name
 */
public record AvailableJob(
		Long jobId,
		JobType jobType ,
		Integer salary,
		Integer requiredExperienceInYears,
		String companyName) {

}
