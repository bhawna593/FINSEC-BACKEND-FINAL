package com.ds.app.serviceImpl;

import com.ds.app.dto.request.CompanyDepartmentRequestDTO;
import com.ds.app.dto.request.CompanyProjectRequestDTO;
import com.ds.app.dto.request.DesignationRequestDTO;
import com.ds.app.dto.response.DepartmentResponseDTO;
import com.ds.app.dto.response.DesignationResponseDTO;
import com.ds.app.dto.response.ProjectResponseDTO;
import com.ds.app.entity.Company;
import com.ds.app.entity.Department;
import com.ds.app.entity.Designation;
import com.ds.app.entity.Project;
import com.ds.app.exception.HrDuplicateResourceException;
import com.ds.app.exception.HrException;
import com.ds.app.exception.HrResourceNotFoundException;
import com.ds.app.repository.CompanyRepository;
import com.ds.app.repository.DepartmentRepository;
import com.ds.app.repository.DesignationRepository;
import com.ds.app.repository.ProjectRepository;
import com.ds.app.service.CompanyAdminConfigService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class CompanyAdminConfigServiceImpl implements CompanyAdminConfigService {

    @Autowired private DepartmentRepository departmentRepository;
    @Autowired private ProjectRepository projectRepository;
    @Autowired private DesignationRepository designationRepository;
    @Autowired private CompanyRepository companyRepository;

    @Override
    public List<DepartmentResponseDTO> getDepartmentsForCompany(Long companyId) {
        Company company = findCompanyOrThrow(companyId);
        return departmentRepository.findByCompany(company).stream().map(this::toDepartmentResponse).collect(Collectors.toList());
    }

    @Override
    public DepartmentResponseDTO createDepartment(Long companyId, CompanyDepartmentRequestDTO req) {
        Company company = findCompanyOrThrow(companyId);
        if (req.getCode() != null && departmentRepository.existsByCodeAndCompany(req.getCode(), company)) {
            throw new HrDuplicateResourceException("Department", "Code", req.getCode());
        }

        Department department = new Department();
        department.setName(req.getName());
        department.setCode(req.getCode());
        department.setStatus(req.getStatus() != null ? req.getStatus() : "ACTIVE");
        department.setCompany(company);
        return toDepartmentResponse(departmentRepository.save(department));
    }

    @Override
    public DepartmentResponseDTO updateDepartment(Long companyId, Long id, CompanyDepartmentRequestDTO req) {
        Company company = findCompanyOrThrow(companyId);
        Department department = findDepartmentOrThrow(id);
        ensureSameCompany(company, department.getCompanyId());

        if (req.getCode() != null) {
            Optional<Department> existing = departmentRepository.findByCodeAndCompany(req.getCode(), company);
            if (existing.isPresent() && !existing.get().getId().equals(id)) {
                throw new HrDuplicateResourceException("Department", "Code", req.getCode());
            }
        }

        department.setName(req.getName());
        department.setCode(req.getCode());
        department.setStatus(req.getStatus() != null ? req.getStatus() : department.getStatus());
        return toDepartmentResponse(departmentRepository.save(department));
    }

    @Override
    public void deleteDepartment(Long companyId, Long id) {
        Company company = findCompanyOrThrow(companyId);
        Department department = findDepartmentOrThrow(id);
        ensureSameCompany(company, department.getCompanyId());
        departmentRepository.deleteById(id);
    }

    @Override
    public List<ProjectResponseDTO> getProjectsForCompany(Long companyId) {
        Company company = findCompanyOrThrow(companyId);
        return projectRepository.findByCompany(company).stream().map(this::toProjectResponse).collect(Collectors.toList());
    }

    @Override
    public ProjectResponseDTO createProject(Long companyId, CompanyProjectRequestDTO req) {
        Company company = findCompanyOrThrow(companyId);
        Project project = new Project();
        project.setName(req.getName());
        project.setStatus(req.getStatus() != null ? req.getStatus() : "ACTIVE");
        project.setCompany(company);
        if (req.getDepartmentId() != null) {
            project.setDepartment(findDepartmentForCompanyOrThrow(company, req.getDepartmentId()));
        }
        project.setStartDate(req.getStartDate());
        project.setEndDate(req.getEndDate());
        return toProjectResponse(projectRepository.save(project));
    }

    @Override
    public ProjectResponseDTO updateProject(Long companyId, Long id, CompanyProjectRequestDTO req) {
        Company company = findCompanyOrThrow(companyId);
        Project project = findProjectOrThrow(id);
        ensureSameCompany(company, project.getCompanyId());

        if (req.getName() != null) project.setName(req.getName());
        if (req.getStatus() != null) project.setStatus(req.getStatus());
        if (req.getDepartmentId() != null) {
            project.setDepartment(findDepartmentForCompanyOrThrow(company, req.getDepartmentId()));
        }
        if (req.getStartDate() != null) project.setStartDate(req.getStartDate());
        if (req.getEndDate() != null) project.setEndDate(req.getEndDate());
        return toProjectResponse(projectRepository.save(project));
    }

    @Override
    public void deleteProject(Long companyId, Long id) {
        Company company = findCompanyOrThrow(companyId);
        Project project = findProjectOrThrow(id);
        ensureSameCompany(company, project.getCompanyId());
        projectRepository.deleteById(id);
    }

    @Override
    public List<DesignationResponseDTO> getDesignationsForCompany(Long companyId) {
        Company company = findCompanyOrThrow(companyId);
        return designationRepository.findByCompany(company).stream().map(this::toDesignationResponse).collect(Collectors.toList());
    }

    @Override
    public DesignationResponseDTO createDesignation(Long companyId, DesignationRequestDTO req) {
        Company company = findCompanyOrThrow(companyId);
        Department department = findDepartmentForCompanyOrThrow(company, req.getDepartmentId());

        if (designationRepository.existsByCompanyAndDepartmentAndDesignationName(company, department, req.getDesignationName())) {
            throw new HrDuplicateResourceException("Designation", "Name", req.getDesignationName());
        }

        Designation designation = new Designation();
        designation.setDesignationName(req.getDesignationName());
        designation.setLevel(req.getLevel());
        designation.setCompany(company);
        designation.setDepartment(department);
        return toDesignationResponse(designationRepository.save(designation));
    }

    @Override
    public DesignationResponseDTO updateDesignation(Long companyId, Long id, DesignationRequestDTO req) {
        Company company = findCompanyOrThrow(companyId);
        Designation designation = findDesignationOrThrow(id);
        ensureSameCompany(company, designation.getCompanyId());

        Department department = designation.getDepartment();
        if (req.getDepartmentId() != null) {
            department = findDepartmentForCompanyOrThrow(company, req.getDepartmentId());
        }

        if (req.getDesignationName() != null && department != null) {
            Optional<Designation> existing = designationRepository.findByCompanyAndDepartmentAndDesignationName(company, department, req.getDesignationName());
            if (existing.isPresent() && !existing.get().getDesigId().equals(id)) {
                throw new HrDuplicateResourceException("Designation", "Name", req.getDesignationName());
            }
            designation.setDesignationName(req.getDesignationName());
        }

        if (req.getLevel() != null) {
            designation.setLevel(req.getLevel());
        }
        if (department != null) {
            designation.setDepartment(department);
        }
        return toDesignationResponse(designationRepository.save(designation));
    }

    @Override
    public void deleteDesignation(Long companyId, Long id) {
        Company company = findCompanyOrThrow(companyId);
        Designation designation = findDesignationOrThrow(id);
        ensureSameCompany(company, designation.getCompanyId());
        designationRepository.deleteById(id);
    }

    private DepartmentResponseDTO toDepartmentResponse(Department department) {
        DepartmentResponseDTO response = new DepartmentResponseDTO();
        response.setId(department.getId());
        response.setName(department.getName());
        response.setCode(department.getCode());
        response.setStatus(department.getStatus());
        response.setCompanyId(department.getCompanyId());
        response.setCompanyName(resolveCompanyName(department.getCompanyId()));
        return response;
    }

    private ProjectResponseDTO toProjectResponse(Project project) {
        ProjectResponseDTO response = new ProjectResponseDTO();
        response.setId(project.getId());
        response.setName(project.getName());
        response.setStatus(project.getStatus());
        response.setStartDate(project.getStartDate());
        response.setEndDate(project.getEndDate());
        response.setCompanyId(project.getCompanyId());
        response.setCompanyName(resolveCompanyName(project.getCompanyId()));
        response.setDepartmentId(project.getDepartmentId());
        response.setDepartmentName(resolveDepartmentName(project.getDepartmentId()));
        return response;
    }

    private DesignationResponseDTO toDesignationResponse(Designation designation) {
        DesignationResponseDTO response = new DesignationResponseDTO();
        response.setDesigId(designation.getDesigId());
        response.setDesignationName(designation.getDesignationName());
        response.setLevel(designation.getLevel());
        response.setCompanyId(designation.getCompanyId());
        response.setCompanyName(resolveCompanyName(designation.getCompanyId()));
        response.setDepartmentId(designation.getDepartmentId());
        response.setDepartmentName(resolveDepartmentName(designation.getDepartmentId()));
        return response;
    }

    private Company findCompanyOrThrow(Long companyId) {
        if (companyId == null) {
            throw new HrException("Company is required", HttpStatus.BAD_REQUEST, "HR_VALIDATION_FAILED");
        }
        return companyRepository.findById(companyId)
                .orElseThrow(() -> new HrResourceNotFoundException("Company", companyId));
    }

    private Department findDepartmentOrThrow(Long departmentId) {
        if (departmentId == null) {
            throw new HrException("Department is required", HttpStatus.BAD_REQUEST, "HR_VALIDATION_FAILED");
        }
        return departmentRepository.findById(departmentId)
                .orElseThrow(() -> new HrResourceNotFoundException("Department", departmentId));
    }

    private Department findDepartmentForCompanyOrThrow(Company company, Long departmentId) {
        Department department = findDepartmentOrThrow(departmentId);
        ensureSameCompany(company, department.getCompanyId());
        return department;
    }

    private Project findProjectOrThrow(Long projectId) {
        if (projectId == null) {
            throw new HrException("Project is required", HttpStatus.BAD_REQUEST, "HR_VALIDATION_FAILED");
        }
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new HrResourceNotFoundException("Project", projectId));
    }

    private Designation findDesignationOrThrow(Long designationId) {
        if (designationId == null) {
            throw new HrException("Designation is required", HttpStatus.BAD_REQUEST, "HR_VALIDATION_FAILED");
        }
        return designationRepository.findById(designationId)
                .orElseThrow(() -> new HrResourceNotFoundException("Designation", designationId));
    }

    private void ensureSameCompany(Company company, Long ownedCompanyId) {
        if (ownedCompanyId == null || !ownedCompanyId.equals(company.getId())) {
            throw new HrException("Not found or not your company", HttpStatus.FORBIDDEN, "HR_ACCESS_DENIED");
        }
    }

    private String resolveCompanyName(Long companyId) {
        if (companyId == null) {
            return null;
        }
        return companyRepository.findById(companyId).map(Company::getName).orElse(null);
    }

    private String resolveDepartmentName(Long departmentId) {
        if (departmentId == null) {
            return null;
        }
        return departmentRepository.findById(departmentId).map(Department::getName).orElse(null);
    }
}
