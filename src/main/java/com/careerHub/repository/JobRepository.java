package com.careerHub.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.careerHub.entity.job;

public interface JobRepository extends JpaRepository<job,Long> {

	List<job> findByLocation(String location);
	List<job> findByLocationAndExperience(String location,Integer experience);
	boolean existsByCompanyId(Long companyId);
}
