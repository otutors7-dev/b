package com.jobportal.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jobportal.dtos.AppliedJob;
import com.jobportal.dtos.AvailableJob;
import com.jobportal.dtos.JobApplicationRequest;
import com.jobportal.service.JobApplicationService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/job-applications")
@RequiredArgsConstructor

public class JobApplicationController {
	private final JobApplicationService applicationService;
	/*
	 *  Desc - get available jobs 
	 * URI - /job-applications/available/{candidateId}
	 * Method - GET
	 * Payload - path variable - candidate ID
	 * Success Resp - List<Job DTO> , SC 200
	 * Empty list - SC 204
	 */
	@GetMapping("/available/{candidateId}")
	public ResponseEntity<?> getAvailableJobs(@PathVariable Long candidateId)
	{
		System.out.println("in get avlable jobs "+candidateId);
		List<AvailableJob> list = applicationService.getAvailableJobsByCandidate(candidateId);
		if(list.isEmpty()) {
			return ResponseEntity.noContent().build();
		}
		return ResponseEntity.ok(list);
	}
	
	
	/*
	 *  Desc - get applied jobs 
	 * URI - /job-applications/applied/{candidateId}
	 * Method - GET
	 * Payload - path variable - candidate ID
	 * Success Resp - List<AppliedJobDTO> , SC 200
	 * Empty list - SC 204
	 */
	@GetMapping("/applied/{candidateId}")
	public ResponseEntity<?> getApplidedJobs(@PathVariable Long candidateId)
	{
		System.out.println("in get applied jobs "+candidateId);
		List<AppliedJob> appliedJobs=applicationService.getAppliedJobs(candidateId);
		if (appliedJobs.isEmpty()) {
			return ResponseEntity.noContent().build();
		}
		return ResponseEntity.ok(appliedJobs);
	}
	
	
	/*
	 * Desc - Apply for Job (ROLE_CANDIDATE)
	 * URI - /job-applications
	 * Method - POST
	 * Payload - JSON (job id , candidate id , cover letter)
	 * Success Resp - Api resp DTO (success)
	 * Failed Resp - Api resp DTO (Failed)
	 * DB Action - A rec inserted in job_applications table linked with FKs
	 */
	@PostMapping
	public ResponseEntity<?> applyForJob(@RequestBody @Valid JobApplicationRequest request)
	{
		System.out.println("in apply "+request);
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(applicationService.applyForJob(request));
	}
	
	

}
