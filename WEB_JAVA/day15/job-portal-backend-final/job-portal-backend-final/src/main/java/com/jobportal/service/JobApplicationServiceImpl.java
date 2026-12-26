package com.jobportal.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jobportal.custom.exceptions.ResourceAlreadyExistsException;
import com.jobportal.custom.exceptions.ResourceNotFoundException;
import com.jobportal.dtos.ApiResponse;
import com.jobportal.dtos.AppliedJob;
import com.jobportal.dtos.AvailableJob;
import com.jobportal.dtos.JobApplicationRequest;
import com.jobportal.entities.Candidate;
import com.jobportal.entities.Job;
import com.jobportal.entities.JobApplication;
import com.jobportal.entities.JobStatus;
import com.jobportal.repository.CandidateRepository;
import com.jobportal.repository.JobApplicationRepository;
import com.jobportal.repository.JobRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class JobApplicationServiceImpl implements JobApplicationService { 
	private final JobApplicationRepository jobApplicationRepository;
	private final CandidateRepository candidateRepository;
	private final JobRepository jobRepository;

	@Override
	public List<AvailableJob> getAvailableJobsByCandidate(Long candidateId) {
		if(candidateRepository.existsById(candidateId)) {
		// TODO Auto-generated method stub
		return jobApplicationRepository.getAvailableJobs(JobStatus.AVAILABLE,
				candidateId);
		}
		throw new ResourceNotFoundException("Invalid Candidate ID !!!!");
	}

	@Override
	public List<AppliedJob> getAppliedJobs(Long candidateId) {
		
		return jobApplicationRepository.getMyAppliedJobs(candidateId);
	}

	@Override
	public ApiResponse applyForJob(JobApplicationRequest request) {
		// 1.validate if job exists & available
		Job job=jobRepository.findByIdAndStatus(request.jobId(),JobStatus.AVAILABLE)
				.orElseThrow(() -> new ResourceNotFoundException("Invalid Job Id or unavailable"));
		//2. validate if candidate exists & available
		Candidate candidate=candidateRepository.findByIdAndStatusTrue(request.candidateId())
				.orElseThrow(() -> new ResourceNotFoundException("Invalid Candidate  Id or unavailable"));
		//3. check for dup application
		if(jobApplicationRepository.existsByAppliedJobIdAndApplicantId(request.jobId(),request.candidateId()))
			throw new ResourceAlreadyExistsException("You have already applied for this job!!!!!");
		//4. Create transient JobApplication entity
		JobApplication application=new JobApplication(request.coverLetter());
		//5. establish uni direction asso JobApplication --> Job
		application.setAppliedJob(job);
		//6. establish uni direction asso JobApplication --> Candidate
		application.setApplicant(candidate);
		//7. save
		JobApplication savedApplication = jobApplicationRepository.save(application);
		return new ApiResponse("Success",LocalDateTime.now(),"Job applied with ID="+savedApplication.getId());
	}
	
	
	

}
