package com.ds.app.repository;

import com.ds.app.entity.CompanyAdmin;
import com.ds.app.entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

@Repository
public interface CompanyAdminRepository extends JpaRepository<CompanyAdmin, Long> {
    Optional<CompanyAdmin> findByUsername(String username);
    Optional<CompanyAdmin> findByEmail(String email);
    Optional<CompanyAdmin> findByCompany(Company company);
    List<CompanyAdmin> findByCompanyId(Long companyId);
}
