package com.jobportal.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jobportal.entities.Candidate;

public interface CandidateRepository extends JpaRepository<Candidate,Long> {
	//check for dup phone
	boolean existsByPhone(String phone);
	//validate if candidate exists
	Optional<Candidate> findByIdAndStatusTrue(Long candidateId);
}
