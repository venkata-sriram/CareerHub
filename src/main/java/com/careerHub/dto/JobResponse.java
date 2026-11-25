package com.careerHub.dto;

import java.math.BigDecimal;

public class JobResponse {

	private Long id;
	private String title;
	private String description;
	private String location;
	private BigDecimal salary;
	private Integer experience;
	private CompanyResponse company;
	
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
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
	public CompanyResponse getCompany() {
		return company;
	}
	public void setCompany(CompanyResponse company) {
		this.company = company;
	}
}
