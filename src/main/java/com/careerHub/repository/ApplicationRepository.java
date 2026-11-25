package com.careerHub.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.careerHub.entity.Application;

public interface ApplicationRepository extends JpaRepository<Application,Long> {

	
	  boolean existsByUserIdAndJobId(Long userId,Long jobId);
	  List<Application> findByUserId(Long userId);
	  List<Application> findByJobCompanyOwnerId(Long ownerId);
	  boolean existsByJobId(Long jobId);
}
