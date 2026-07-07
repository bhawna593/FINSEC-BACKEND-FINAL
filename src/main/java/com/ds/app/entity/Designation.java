package com.ds.app.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "designation", uniqueConstraints = {
		@UniqueConstraint(name = "uk_designation_company_department_name", columnNames = {"company_id", "department_id", "designation_name"})
})
public class Designation {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long desigId;

	@Column(name = "designation_name", nullable = false)
	private String designationName;

	private Integer level;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "company_id")
	@JsonIgnore
	private Company company;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "department_id")
	@JsonIgnore
	private Department department;

	public Long getCompanyId() {
		return company != null ? company.getId() : null;
	}

	public Long getDepartmentId() {
		return department != null ? department.getId() : null;
	}

	public Long getDesigId() {
		return desigId;
	}

	public void setDesigId(Long desigId) {
		this.desigId = desigId;
	}

	public String getDesignationName() {
		return designationName;
	}

	public void setDesignationName(String designationName) {
		this.designationName = designationName;
	}

}
