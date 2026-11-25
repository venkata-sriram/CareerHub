package com.careerHub.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.careerHub.dto.JobRequest;
import com.careerHub.dto.JobResponse;
import com.careerHub.service.JobService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/jobs")
public class JobController {

	private final JobService jobService;
	
	 public JobController(JobService jobService)
	 {
		 this.jobService = jobService;
	 }
	 
	 
	 @PostMapping
	 public JobResponse createJob(@Valid @RequestBody JobRequest request,Authentication authentication)
	 {
		 String email = authentication.getName();
		return jobService.createJob(request,email);
	 }
	 
	
	 
	 @GetMapping
	 public List<JobResponse> getJobs( @RequestParam(required= false) String location,@RequestParam (required = false)Integer experience)
	 {
		 if(location !=null && experience !=null)
		 {
			 return jobService.getJobByLocationandExperience(location,experience);
		 }
		 
		 if(location != null)
		 {
			 return jobService.getJobByLocation(location);
		 }
		 return jobService.getJobs();
		 
	 }
	 @GetMapping("/{id}")
	 public JobResponse getJobById(@PathVariable Long id)
	 {
		 return jobService.getJobById(id);
	 }
	 
	 @PutMapping("/{id}")
	 public JobResponse updateJob( @PathVariable Long id,@Valid @RequestBody JobRequest request,Authentication authentication)
	 {
		 String email = authentication.getName();
		 return jobService.updateJob(id,request,email);
	 }
	
	 @DeleteMapping("/{id}")
	 public ResponseEntity<String> deleteJob(@PathVariable Long id,Authentication authentication)
	 {
		 String email = authentication.getName();
		jobService.deleteJob(id,email);
		return ResponseEntity.ok("job deleted sucessfully");
	 }
}
