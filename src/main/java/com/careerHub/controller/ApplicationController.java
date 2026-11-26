package com.careerHub.controller;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;

import com.careerHub.dto.ApplicationRequest;
import com.careerHub.dto.ApplicationResponse;
import com.careerHub.dto.ApplicationStatusRequest;
import com.careerHub.service.ApplicationService;

@RestController
@RequestMapping("/api/application")
public class ApplicationController {

	private final ApplicationService applicationService;
	
	ApplicationController(ApplicationService applicationService)
	{
		this.applicationService = applicationService;
	}
	
	
	@PostMapping
	public ApplicationResponse createApplication(@Valid @RequestBody ApplicationRequest request,Authentication authentication)
	{
		String email  = authentication.getName();
		return applicationService.createApplication(request,email);
	}
	
	@GetMapping
	public List<ApplicationResponse> viewMyApplications( Authentication authentication)
	{
		String email = authentication.getName();
		
		return applicationService.viewMyApplications(email);
	}
	
	@GetMapping("/employer")
	public List<ApplicationResponse> getEmployerApplications(Authentication authentication)
	{
		String email = authentication.getName();
		
		return applicationService.getEmployerApplications(email);
	}
	
	@PutMapping("/{applicationId}/status")
	public ApplicationResponse updateApplicationStatus(@PathVariable Long applicationId ,@Valid @RequestBody ApplicationStatusRequest request,Authentication authentication)
	{
		String email = authentication.getName();

    return applicationService.updateApplicationStatus(applicationId,request.getStatus(),email);
	}
	
	@GetMapping("/{id}")
	public ApplicationResponse getApplicationById(@PathVariable Long id, Authentication authentication)
	{
		return applicationService.getApplicationById(id, authentication.getName());
	}
	
}
