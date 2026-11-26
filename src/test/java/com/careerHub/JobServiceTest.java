package com.careerHub;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.careerHub.dto.JobRequest;
import com.careerHub.entity.Company;
import com.careerHub.entity.User;
import com.careerHub.entity.job;
import com.careerHub.exception.CompanyNotOwnedException;
import com.careerHub.repository.ApplicationRepository;
import com.careerHub.repository.CompanyRepository;
import com.careerHub.repository.JobRepository;
import com.careerHub.repository.UserRepository;
import com.careerHub.service.JobService;

import static org.mockito.Mockito.mock;

class JobServiceTest {

	private ApplicationRepository applicationRepository;
	private JobRepository jobRepository;
	private CompanyRepository companyRepository;
	private UserRepository userRepository;
	private JobService jobService;

	@BeforeEach
	void setUp() {
		applicationRepository = mock(ApplicationRepository.class);
		jobRepository = mock(JobRepository.class);
		companyRepository = mock(CompanyRepository.class);
		userRepository = mock(UserRepository.class);
		jobService = new JobService(jobRepository, companyRepository, userRepository, applicationRepository);
	}

	@Test
	void preventsEmployerFromUpdatingAnotherEmployersJob() {
		User requester = new User();
		requester.setId(5L);
		User owner = new User();
		owner.setId(9L);
		Company company = new Company();
		company.setOwner(owner);
		job opening = new job();
		opening.setCompany(company);
		when(userRepository.findByEmail("requester@example.com")).thenReturn(Optional.of(requester));
		when(jobRepository.findById(3L)).thenReturn(Optional.of(opening));

		assertThrows(CompanyNotOwnedException.class,
				() -> jobService.updateJob(3L, new JobRequest(), "requester@example.com"));
		verify(jobRepository, never()).save(opening);
	}
}
