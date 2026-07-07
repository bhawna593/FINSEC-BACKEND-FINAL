package com.ds.app.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ds.app.entity.Designation;
import com.ds.app.entity.Company;
import com.ds.app.entity.Department;

public interface DesignationRepository extends JpaRepository<Designation, Long> {
	Optional<Designation> findById(Long designationId);
	java.util.List<Designation> findByCompany(com.ds.app.entity.Company company);
	Optional<Designation> findByCompanyAndDepartmentAndDesignationName(Company company, Department department, String designationName);
	boolean existsByCompanyAndDepartmentAndDesignationName(Company company, Department department, String designationName);

}
