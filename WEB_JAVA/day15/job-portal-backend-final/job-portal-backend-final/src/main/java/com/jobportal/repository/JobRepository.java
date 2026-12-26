package com.jobportal.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jobportal.entities.Job;
import com.jobportal.entities.JobStatus;



public interface JobRepository extends JpaRepository<Job,Long> {
	//vaildate if available job exists by id
	Optional<Job>  findByIdAndStatus(Long jobId, JobStatus status);

}
