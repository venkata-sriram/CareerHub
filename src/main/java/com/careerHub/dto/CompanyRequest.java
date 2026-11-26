package com.careerHub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CompanyRequest {

	@NotBlank
	@Size(max = 160)
	private String name;

	@NotBlank
	@Size(max = 160)
	private String location;
	public String getName() {
		return name;
	}
	public String getLocation() {
		return location;
	}
	public void setLocation(String location) {
		this.location = location;
	}
	public void setName(String name) {
		this.name = name;
	}
	
	
	
	
}
