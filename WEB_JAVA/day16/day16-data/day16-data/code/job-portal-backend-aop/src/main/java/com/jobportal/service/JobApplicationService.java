package com.jobportal.service;

import java.util.List;

import org.jspecify.annotations.Nullable;

import com.jobportal.dtos.ApiResponse;
import com.jobportal.dtos.AppliedJob;
import com.jobportal.dtos.AvailableJob;
import com.jobportal.dtos.JobApplicationRequest;

import jakarta.validation.Valid;

public interface JobApplicationService {

	List<AvailableJob> getAvailableJobsByCandidate(Long candidateId);
//apply for job

	List<AppliedJob> getAppliedJobs(Long candidateId);

	ApiResponse applyForJob(JobApplicationRequest request);
	
}
