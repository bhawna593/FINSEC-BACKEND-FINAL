package com.ds.app.service;

import com.ds.app.dto.request.CompanyDepartmentRequestDTO;
import com.ds.app.dto.request.CompanyProjectRequestDTO;
import com.ds.app.dto.request.DesignationRequestDTO;
import com.ds.app.dto.response.DepartmentResponseDTO;
import com.ds.app.dto.response.DesignationResponseDTO;
import com.ds.app.dto.response.ProjectResponseDTO;

import java.util.List;

public interface CompanyAdminConfigService {

    List<DepartmentResponseDTO> getDepartmentsForCompany(Long companyId);

    DepartmentResponseDTO createDepartment(Long companyId, CompanyDepartmentRequestDTO req);

    DepartmentResponseDTO updateDepartment(Long companyId, Long id, CompanyDepartmentRequestDTO req);

    void deleteDepartment(Long companyId, Long id);

    List<ProjectResponseDTO> getProjectsForCompany(Long companyId);

    ProjectResponseDTO createProject(Long companyId, CompanyProjectRequestDTO req);

    ProjectResponseDTO updateProject(Long companyId, Long id, CompanyProjectRequestDTO req);

    void deleteProject(Long companyId, Long id);

    List<DesignationResponseDTO> getDesignationsForCompany(Long companyId);

    DesignationResponseDTO createDesignation(Long companyId, DesignationRequestDTO req);

    DesignationResponseDTO updateDesignation(Long companyId, Long id, DesignationRequestDTO req);

    void deleteDesignation(Long companyId, Long id);
}
