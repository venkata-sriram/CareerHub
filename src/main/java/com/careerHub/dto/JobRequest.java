package com.careerHub.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public class JobRequest {

	@NotBlank
	private String title;
	@NotBlank
	private String description;
	@NotBlank
	private String location;
	
	@NotNull
	@Positive
	private BigDecimal salary;
	@NotNull
	@PositiveOrZero
	private Integer experience;
	
	@NotNull
	@Positive
	private Long companyId;
	
	public Long getCompanyId() {
		return companyId;
	}
	public void setCompanyId(Long companyId) {
		this.companyId = companyId;
	}
	public String getTitle() {
		return title;
	}
	public void setTitle(String title) {
		this.title = title;
	}
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
	public String getLocation() {
		return location;
	}
	public void setLocation(String location) {
		this.location = location;
	}
	public BigDecimal getSalary() {
		return salary;
	}
	public void setSalary(BigDecimal salary) {
		this.salary = salary;
	}
	public Integer getExperience() {
		return experience;
	}
	public void setExperience(Integer experience) {
		this.experience = experience;
	}
	
	@Override
	public String toString() {
	    return "JobRequest [title=" + title
	            + ", description=" + description
	            + ", location=" + location
	            + ", salary=" + salary
	            + ", experience=" + experience
	            + ", companyId=" + companyId + "]";
	}
	
	
}
