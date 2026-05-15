package com.ds.app.repository;

import java.util.Optional;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ds.app.entity.Permission;

public interface PermissionRepository extends JpaRepository<Permission, Long>{
	
	Boolean existsByCode(String Code);
	Optional<Permission> findByCode(String Code);
	
	@Query("SELECT p from Permission p where p.code IN :codes")
	Set<Permission> findByCodeIn(@Param("codes") Set<String> codes);

}
