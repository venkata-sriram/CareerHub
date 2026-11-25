package com.careerHub.dto;

import java.time.LocalDateTime;

public class ApplicationResponse {

private Long id;
private Long userId;
private Long jobId;
private String status;
private LocalDateTime appliedAt;
public Long getId() {
	return id;
}
public void setId(Long id) {
	this.id = id;
}
public Long getUserId() {
	return userId;
}
public void setUserId(Long userId) {
	this.userId = userId;
}
public Long getJobId() {
	return jobId;
}
public void setJobId(Long jobId) {
	this.jobId = jobId;
}
public String getStatus() {
	return status;
}
public void setStatus(String status) {
	this.status = status;
}
public LocalDateTime getAppliedAt() {
	return appliedAt;
}
public void setAppliedAt(LocalDateTime appliedAt) {
	this.appliedAt = appliedAt;
}


	
	
	
}
