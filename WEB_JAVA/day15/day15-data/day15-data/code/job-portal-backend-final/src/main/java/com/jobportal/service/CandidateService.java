package com.jobportal.service;

import org.jspecify.annotations.Nullable;

import com.jobportal.dtos.ApiResponse;
import com.jobportal.dtos.CandidateRegRequest;
import com.jobportal.dtos.CandidateResp;

import jakarta.validation.Valid;

public interface CandidateService {

	CandidateResp getCandidateDetails(Long candidateId);
//get candidate details by its id (for the candidate dashboard)
	//register candidate

	ApiResponse signUp(CandidateRegRequest request);
}
