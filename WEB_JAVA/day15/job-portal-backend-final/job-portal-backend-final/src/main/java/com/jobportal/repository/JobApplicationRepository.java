package com.jobportal.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.jobportal.dtos.AppliedJob;
import com.jobportal.dtos.AvailableJob;
import com.jobportal.entities.JobApplication;
import com.jobportal.entities.JobStatus;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {

	//get available jobs for the candidate
	@Query("""
			  select new com.jobportal.dtos.AvailableJob
			  (j.id,j.jobType,j.salary,j.requiredExperienceInYears,
			c.companyName) from Job j join j.myCompany c 
			  where j.status=:sts and j.id not in 
			  (select ja.appliedJob.id from JobApplication ja where ja.applicant.id=:cid)
			""")
			List<AvailableJob> getAvailableJobs(@Param("sts") JobStatus status,@Param("cid")Long candidateId);
	
	//get candidate's applied jobs
	@Query("""
			   select new com.jobportal.dtos.AppliedJob
			   (ja.createdOn,j.title,j.salary,j.location,ja.status)  
			   from JobApplication ja 
			join ja.appliedJob j
			where ja.applicant.id=:cid 
			""")
			 List<AppliedJob> getMyAppliedJobs(@Param("cid") Long candidateId);

	//check for dup application
	boolean 
	existsByAppliedJobIdAndApplicantId(Long jobId,Long CandidateId);
}
