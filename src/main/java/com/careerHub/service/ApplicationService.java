package com.careerHub.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.careerHub.dto.ApplicationRequest;
import com.careerHub.dto.ApplicationResponse;
import com.careerHub.entity.Application;
import com.careerHub.entity.Company;
import com.careerHub.entity.User;
import com.careerHub.entity.job;
import com.careerHub.exception.ApplicationAlreadyExistsException;
import com.careerHub.exception.ApplicationNotFoundException;
import com.careerHub.exception.CompanyNotOwnedException;
import com.careerHub.repository.ApplicationRepository;
import com.careerHub.repository.JobRepository;
import com.careerHub.repository.UserRepository;

@Service
public class ApplicationService {

	
	private final ApplicationRepository applicationRepository;
	private final JobRepository jobRepository;
	private final UserRepository userRepository;
	
	 public ApplicationService(ApplicationRepository applicationRepository,JobRepository jobRepository,UserRepository userRepository)
	 {
		 this.applicationRepository= applicationRepository;
		 this.jobRepository= jobRepository;
		 this.userRepository= userRepository;
	 }
	 
	 
	 public ApplicationResponse createApplication(ApplicationRequest request, String email)
	 {
		 User user = userRepository.findByEmail(email).orElseThrow(()-> new RuntimeException("Email not Found"));
		 
		 job job = jobRepository.findById(request.getJobId()).orElseThrow(()-> new RuntimeException("Id not Found"));
		 
		  if(applicationRepository.existsByUserIdAndJobId(user.getId(), job.getId()))
		  {
			  throw new ApplicationAlreadyExistsException("Application alredy exists");
		  }
		 
		 Application application = new Application();
		 
		 application.setUser(user);
		 application.setJob(job);
		 application.setStatus("APPLIED");
		 application.setAppliedAt(LocalDateTime.now());
		 
		 Application savedApplication  = applicationRepository.save(application);
		 return applicationToResponse(savedApplication);
		 
	 }
	 
	 public ApplicationResponse applicationToResponse(Application application)
	 {
		  ApplicationResponse response = new ApplicationResponse();
		  
		  response.setId(application.getId());
		  response.setJobId(application.getJob().getId());
		  response.setUserId(application.getUser().getId());
		  response.setStatus(application.getStatus());
		  response.setAppliedAt(application.getAppliedAt());
		  
		  return response;
		  
	 }
	 
	 
	 public List<ApplicationResponse> viewMyApplications(String email)
	 {
		 User user = userRepository.findByEmail(email).orElseThrow(()->new RuntimeException("emailNot Found"));
		 
		List<Application> applications = applicationRepository.findByUserId(user.getId());
		
		return applications
				.stream()
				.map(this::applicationToResponse)
				.toList();
		
	 }
	 
	 public List<ApplicationResponse> getEmployerApplications(String email)
		{
			User user = userRepository.findByEmail(email).orElseThrow(()->  new RuntimeException("Email not Found"));
			
			List<Application> applications = applicationRepository.findByJobCompanyOwnerId(user.getId());
			
			return applications
					.stream()
					.map(this::applicationToResponse)
					.toList();
			
		}
	 
	 public ApplicationResponse getApplicationById(Long id)
	 {
		 
		 Application application  = applicationRepository.findById(id).orElseThrow(()-> new ApplicationNotFoundException("Application is not Found"));
		 
		 return applicationToResponse(application);
	 }
	 
	 public ApplicationResponse updateApplicationStatus(Long applicationId, String status,String email)
	 {
		 User  employer = userRepository.findByEmail(email).orElseThrow(()-> new RuntimeException("Email Not FOUND"));
		 
		 Application application = applicationRepository.findById(applicationId).orElseThrow(()-> new RuntimeException("Email Not FOUND"));
		 job job = application.getJob();
		 
		 Company company = job.getCompany();
		 
		 if(!company.getOwner().getId().equals(employer.getId()))
		 {
			 throw new CompanyNotOwnedException(
		                "You do not own this job's company");
		 }
		 
		 application.setStatus(status);
		 System.out.println("STATUS RECEIVED = " + status);
		 System.out.println("STATUS AFTER SET = " + application.getStatus());

		 
		 Application updateApplication = applicationRepository.save(application);
		 System.out.println("STATUS AFTER SAVE = " + updateApplication.getStatus());
		 
		 return applicationToResponse(updateApplication);
	 }
}
