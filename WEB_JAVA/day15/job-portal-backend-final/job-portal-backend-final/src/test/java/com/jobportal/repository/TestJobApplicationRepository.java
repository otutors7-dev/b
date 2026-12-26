package com.jobportal.repository;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase.Replace;

import com.jobportal.dtos.AvailableJob;
import com.jobportal.entities.JobStatus;

@DataJpaTest
@AutoConfigureTestDatabase(replace = Replace.NONE)
class TestJobApplicationRepository {
	@Autowired
	private JobApplicationRepository repo;

	@Test
	void testGetAvailableJobs() {
		List<AvailableJob> availableJobs = repo.getAvailableJobs(JobStatus.AVAILABLE,4l);
		availableJobs.forEach(System.out::println);
		assertEquals(3,availableJobs.size());
	}

}
