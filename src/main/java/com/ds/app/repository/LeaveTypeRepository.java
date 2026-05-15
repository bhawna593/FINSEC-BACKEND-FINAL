package com.ds.app.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ds.app.entity.LeaveType;

public interface LeaveTypeRepository extends JpaRepository<LeaveType, Long>{

	boolean existsByName(String name);
	
	
	 Optional<LeaveType> findByName(String name);

}
