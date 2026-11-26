package com.careerHub.controller;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;

import com.careerHub.dto.CompanyRequest;
import com.careerHub.dto.CompanyResponse;
import com.careerHub.service.CompanyService;

@RestController
@RequestMapping("/api/company/")
public class CompanyController {

	
	
	private final CompanyService companyService;
	
	public CompanyController(CompanyService companyService)
	{
		this.companyService = companyService;
	}
	
	
	@PostMapping
	public CompanyResponse createCompany(@Valid @RequestBody CompanyRequest companyRequest,Authentication authentication)
	{
		String email = authentication.getName();
	   return companyService.createCompany(companyRequest,email);
	}
	
	
	@GetMapping
	public List<CompanyResponse> getCompanies()
	{
		return companyService.getCompanies();
	}
	
	@GetMapping("/{id}")
	public CompanyResponse getCompanyId(@PathVariable Long id)
	{
		return companyService.getCompanyById(id);
	}
	
	@PutMapping("/{id}")
	public CompanyResponse updateCompany(@PathVariable Long id,@Valid @RequestBody CompanyRequest companyRequest)
	{
		return companyService.updateCompany(id,companyRequest);
	}
	
	@DeleteMapping("/{id}")
	public void deleteCompany(@PathVariable Long id)
	{
		companyService.deleteCompany(id);
	}
	
	
	
	
}
