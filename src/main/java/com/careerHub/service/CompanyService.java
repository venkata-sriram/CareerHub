package com.careerHub.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.careerHub.dto.CompanyRequest;
import com.careerHub.dto.CompanyResponse;
import com.careerHub.entity.Company;
import com.careerHub.entity.User;
import com.careerHub.exception.CompanyHasJobsException;
import com.careerHub.exception.CompanyNotFoundException;
import com.careerHub.repository.CompanyRepository;
import com.careerHub.repository.JobRepository;
import com.careerHub.repository.UserRepository;

@Service
public class CompanyService {
	
	
	private final  CompanyRepository companyRepository;
	private final JobRepository jobRepository;
	private final UserRepository userRepository;
	public CompanyService(CompanyRepository companyRepository,JobRepository jobRepository,UserRepository userRepository)
	{
		this.companyRepository = companyRepository;
		this.jobRepository= jobRepository;
		this.userRepository= userRepository;
	}
	
	
	
	public CompanyResponse createCompany(CompanyRequest companyRequest,String email)
	{
		Company company = new Company();
		company.setName(companyRequest.getName());
		company.setLocation(companyRequest.getLocation());
		
		User user = userRepository.findByEmail(email).orElseThrow(()-> new RuntimeException("Email Not FOUND"));
		     company.setOwner(user);
		Company createsCompany = companyRepository.save(company);
		
		return companyToResponse(createsCompany);
	}
	
	public List<CompanyResponse> getCompanies()
	{
		List<Company> companies =companyRepository.findAll();
		
		
		List<CompanyResponse> responses = new ArrayList<>();
		
		for(Company company :companies )
		{
			responses.add(companyToResponse(company));
		}
		return responses;
	}
	
	
	public CompanyResponse getCompanyById(Long id)
	{
		Company company = companyRepository.findById(id).orElseThrow(()-> new CompanyNotFoundException("company not Found"));
		
		return companyToResponse(company);
		
	}
	
	public CompanyResponse updateCompany(Long id ,CompanyRequest companyrequest)
	{
		 Company company = companyRepository.findById(id).orElseThrow(()-> new RuntimeException("CopmanyId nOT Found"));
		 
		 
		 company.setName(companyrequest.getName());
		 company.setLocation(companyrequest.getLocation());
		 
		 Company updatedCompany = companyRepository.save(company);
		 
		 return companyToResponse(updatedCompany);
	}
	
	
	public void deleteCompany(Long id)
	{
		Company company = companyRepository.findById(id).orElseThrow(()-> new RuntimeException("ID not Found"));
		
		if(jobRepository.existsByCompanyId(id))
		{
			 throw new CompanyHasJobsException("cannot delete company jobs are ata stake");
		}
		  companyRepository.delete(company);
	}
	
	
	
	
	private CompanyResponse companyToResponse(Company company)
	{
		CompanyResponse response = new CompanyResponse();
		
		response.setId(company.getId());
		response.setName(company.getName());
		response.setLocation(company.getLocation());
		
	
		return response;
	
		
	}
	
	
	

}
