package com.careerHub;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.careerHub.dto.ApplicationRequest;
import com.careerHub.entity.Application;
import com.careerHub.entity.Company;
import com.careerHub.entity.User;
import com.careerHub.entity.job;
import com.careerHub.exception.ApplicationAlreadyExistsException;
import com.careerHub.exception.CompanyNotOwnedException;
import com.careerHub.repository.ApplicationRepository;
import com.careerHub.repository.JobRepository;
import com.careerHub.repository.UserRepository;
import com.careerHub.service.ApplicationService;

import static org.mockito.Mockito.mock;

class ApplicationServiceTest {

	private ApplicationRepository applicationRepository;
	private JobRepository jobRepository;
	private UserRepository userRepository;
	private ApplicationService applicationService;

	@BeforeEach
	void setUp() {
		applicationRepository = mock(ApplicationRepository.class);
		jobRepository = mock(JobRepository.class);
		userRepository = mock(UserRepository.class);
		applicationService = new ApplicationService(applicationRepository, jobRepository, userRepository);
	}

	@Test
	void preventsDuplicateJobApplications() {
		User applicant = new User();
		applicant.setId(4L);
		job opening = new job();
		opening.setId(12L);
		when(userRepository.findByEmail("candidate@example.com")).thenReturn(Optional.of(applicant));
		when(jobRepository.findById(12L)).thenReturn(Optional.of(opening));
		when(applicationRepository.existsByUserIdAndJobId(4L, 12L)).thenReturn(true);
		ApplicationRequest request = new ApplicationRequest();
		request.setJobId(12L);

		assertThrows(ApplicationAlreadyExistsException.class,
				() -> applicationService.createApplication(request, "candidate@example.com"));
		verify(applicationRepository, never()).save(any(Application.class));
	}

	@Test
	void preventsViewingAnotherUsersApplication() {
		User applicant = new User();
		applicant.setId(1L);
		User requester = new User();
		requester.setId(2L);
		User companyOwner = new User();
		companyOwner.setId(3L);
		Company company = new Company();
		company.setOwner(companyOwner);
		job opening = new job();
		opening.setCompany(company);
		Application application = new Application();
		application.setUser(applicant);
		application.setJob(opening);
		when(applicationRepository.findById(8L)).thenReturn(Optional.of(application));
		when(userRepository.findByEmail("other@example.com")).thenReturn(Optional.of(requester));

		assertThrows(CompanyNotOwnedException.class,
				() -> applicationService.getApplicationById(8L, "other@example.com"));
	}
}
