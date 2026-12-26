package com.jobportal.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jobportal.custom.exceptions.ResourceAlreadyExistsException;
import com.jobportal.custom.exceptions.ResourceNotFoundException;
import com.jobportal.dtos.ApiResponse;
import com.jobportal.dtos.CandidateRegRequest;
import com.jobportal.dtos.CandidateResp;
import com.jobportal.entities.Candidate;
import com.jobportal.entities.Role;
import com.jobportal.repository.CandidateRepository;
import com.jobportal.repository.LoginDetailsRepository;

import lombok.RequiredArgsConstructor;
import tools.jackson.databind.json.JsonMapper;

@Service
@Transactional
@RequiredArgsConstructor
public class CandidateServiceImpl implements CandidateService {
	private final CandidateRepository candidateRepository;
	//Jackson supplied object mapper
	private final JsonMapper jsonMapper;
	private final LoginDetailsRepository loginDetailsRepository;

	@Override
	public CandidateResp getCandidateDetails(Long candidateId) {
		// invoke repo's method
		Candidate entity=candidateRepository.findById(candidateId)
				.orElseThrow(() -> new ResourceNotFoundException("Invalid candidate ID "));
		//2. entity -> DTO 
		/*
		 * JsonMapper class
		 * Method
		 * public <R> R convertValue(Object src , Class<R> resultClass)
		 * - Loads & creates the Result class instance & populates matching fields
		 * 
		 */
		return jsonMapper.convertValue(entity,CandidateResp.class);
	}

	@Override
	public ApiResponse signUp(CandidateRegRequest request) {
		// 1. Check for dups - email , phone
		String email=request.myDetails().email();
		String phone=request.phone();
		if(loginDetailsRepository.existsByEmail(email)|| candidateRepository.existsByPhone(phone))
			throw new ResourceAlreadyExistsException("Email or Phone already exists!!!!!");
		//2. Use jsonmapper for transferring state of DTOs -> entities
		Candidate candidate = jsonMapper.convertValue(request, Candidate.class);
		//3 
		candidate.getMyDetails().setRole(Role.ROLE_CANDIDATE);
		//4. save
		Candidate savedCandidate = candidateRepository.save(candidate);
		return new ApiResponse("Success", LocalDateTime.now(), "Candidate Sign up with ID="+savedCandidate.getId());
	}
	
	

}
