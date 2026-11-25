package com.careerHub.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.careerHub.dto.CompanyResponse;
import com.careerHub.dto.JobRequest;
import com.careerHub.dto.JobResponse;
import com.careerHub.entity.Company;
import com.careerHub.entity.User;
import com.careerHub.entity.job;
import com.careerHub.exception.CompanyNotOwnedException;
import com.careerHub.exception.JobHasApplicationsException;
import com.careerHub.exception.JobNotFoundException;
import com.careerHub.repository.ApplicationRepository;
import com.careerHub.repository.CompanyRepository;
import com.careerHub.repository.JobRepository;
import com.careerHub.repository.UserRepository;

@Service
public class JobService {
	private final ApplicationRepository applicationRepository;
	private final JobRepository jobRepository;
	private final CompanyRepository companyRepository;
	private final UserRepository userRepository;

	public JobService(JobRepository jobRepository, CompanyRepository companyRepository, UserRepository userRepository,ApplicationRepository applicationRepository) {
		this.jobRepository = jobRepository;
		this.companyRepository = companyRepository;
		this.userRepository = userRepository;
		this.applicationRepository =applicationRepository;
	}

	

	public JobResponse createJob(JobRequest request, String email) {

		User user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("Email NoT fOUnd"));

		System.out.println("REQUEST = " + request);
		System.out.println("COMPANY ID = " + request.getCompanyId());

		job jobs = new job();

		jobs.setTitle(request.getTitle());
		jobs.setDescription(request.getDescription());
		jobs.setLocation(request.getLocation());
		jobs.setSalary(request.getSalary());
		jobs.setExperience(request.getExperience());

		Company company = companyRepository.findById(request.getCompanyId())
				.orElseThrow(() -> new RuntimeException("Company is not found"));

		if (!company.getOwner().getId().equals(user.getId())) {
			throw new CompanyNotOwnedException("You Dont Own This Company");
		}
		jobs.setCompany(company);
		job addJob = jobRepository.save(jobs);

		return toResponse(addJob);
	}

	public List<JobResponse> getJobs()

	{

		List<job> jobss = jobRepository.findAll();

		ArrayList<JobResponse> responses = new ArrayList<>();

		for (job eachjob : jobss) {

			responses.add(toResponse(eachjob));

		}
		return responses;
	}

	public JobResponse getJobById(Long id) {
		job jobe = jobRepository.findById(id).orElseThrow(() -> new JobNotFoundException("job " + id + " not Found"));

		if (jobe == null) {
			return null;
		}

		return toResponse(jobe);
	}

	public JobResponse updateJob(Long id, JobRequest request, String email) {
		User user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("Email  not found"));

		job jobe = jobRepository.findById(id).orElseThrow(() -> new JobNotFoundException("Job " + id + " not found"));

		Company company = jobe.getCompany();

		if (!company.getOwner().getId().equals(user.getId())) {
			throw new CompanyNotOwnedException("You  dont Own this Company");
		}

		jobe.setTitle(request.getTitle());
		jobe.setDescription(request.getDescription());
		jobe.setLocation(request.getLocation());
		jobe.setSalary(request.getSalary());
		jobe.setExperience(request.getExperience());

		job updatedjob = jobRepository.save(jobe);

		return toResponse(updatedjob);

	}

	public void deleteJob(Long id, String email) {
		User user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("Email  not found"));

		job foundjob = jobRepository.findById(id).orElseThrow(() -> new JobNotFoundException("Job is Not Found"));

		Company company = foundjob.getCompany();
		if (!company.getOwner().getId().equals(user.getId())) {
			throw new CompanyNotOwnedException("You Dont Own this Company");
		}
		if (applicationRepository.existsByJobId(id)) {
		    throw new JobHasApplicationsException(
		        "Cannot delete job because applications exist"
		    );
		}

		jobRepository.delete(foundjob);

	}

	public List<JobResponse> getJobByLocation(String location) {
		List<job> jobsbyLocation = jobRepository.findByLocation(location);

		List<JobResponse> responses = new ArrayList<>();
		for (job Job : jobsbyLocation) {

			responses.add(toResponse(Job));
		}

		return responses;

	}

	public List<JobResponse> getJobByLocationandExperience(String location, Integer experience) {
		List<job> jobsbyLocation = jobRepository.findByLocationAndExperience(location, experience);

		List<JobResponse> responses = new ArrayList<>();
		for (job Job : jobsbyLocation) {

			responses.add(toResponse(Job));
		}

		return responses;

	}

	private CompanyResponse companyToResponse(Company company) {

		if (company == null) {
			return null;
		}
		CompanyResponse response = new CompanyResponse();

		response.setId(company.getId());
		response.setName(company.getName());
		response.setLocation(company.getLocation());

		return response;
	}

	private JobResponse toResponse(job Job) {
		JobResponse response = new JobResponse();

		response.setId(Job.getId());
		response.setTitle(Job.getTitle());
		response.setDescription(Job.getDescription());
		response.setLocation(Job.getLocation());
		response.setSalary(Job.getSalary());
		response.setExperience(Job.getExperience());
		response.setCompany(companyToResponse(Job.getCompany()));

		return response;
	}

}
