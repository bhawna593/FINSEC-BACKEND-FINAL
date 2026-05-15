package com.ds.app.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ds.app.entity.Designation;

public interface DesignationRepository extends JpaRepository<Designation, Long> {
	
	 Optional<Designation> findById(Long designationId);

}
