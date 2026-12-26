package com.jobportal.service;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.jobportal.dtos.ApiResponse;
import com.jobportal.dtos.JobApplicationRequest;

@SpringBootTest
class TestJobApplicationService {
	@Autowired
	private JobApplicationService service;

	@Test
	void testApplyForJob() {
		JobApplicationRequest dto=new JobApplicationRequest(1l, 4l, "Very much interested in the job");
		ApiResponse apiResponse = service.applyForJob(dto);
		assertTrue(apiResponse.status().equals("Success"));
	}

}
