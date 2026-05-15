package com.ds.app.service;

import java.util.List;
import java.util.Map;

public interface ReportService {

    Map<String, Long> getSummary();

    Map<String, Long> countGroupByCompany();

    List<Map<String, Object>> countGroupByDepartment();

    Map<String, Long> countGroupByEmployeeType();

    Map<String, Long> countGroupByStatus();

    long countByCompany(Long companyId);

    long countByDepartment(Long deptId);

    Map<String, Map<String, List<String>>> getCompanyPerspectiveReport();

	List<Map<String, Object>> countGroupByDepartmentAndCompany(Long companyId);

	List<Map<String, Object>> countGroupByProject(Long companyId, Long departmentId);
	
	
}

