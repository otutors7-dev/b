package com.jobportal.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jobportal.dtos.CandidateRegRequest;
import com.jobportal.service.CandidateService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/candidates")
@RequiredArgsConstructor
@Validated
public class CandidateController {
	private final CandidateService candidateService;
	/*
	 * Desc - Get candidate details by its id
	 * URI - /candidates/{userId=candidateId} : thanks to @MapsId
	 * Method - GET
		Request data - using path variable
		Successful Response - candidate resp dto SC 200
		Failed resp - SC 404

	 */
	@GetMapping("/{candidateId}")
	public ResponseEntity<?> getCandidateDetails(@PathVariable @NotNull @Min(2) @Max(6)
			Long candidateId)
	{
		System.out.println("in get candidate details "+candidateId);
		
			return ResponseEntity.ok(candidateService.getCandidateDetails(candidateId));
		
	}
	
	
	
	
	
	/*
	 * Desc - Candidate Registration
	 * URI - /candidates
	 * Method - POST
		Request data - payload (request body )
		Successful Response - Api Resp DTO + SC 201
		Failed resp - SC 400

	 */
	@PostMapping
	public ResponseEntity<?> registerNewCandidate(@RequestBody @Valid CandidateRegRequest request) {
		System.out.println("in candidate reg "+request);
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(candidateService.signUp(request));
	}
	
	

}
