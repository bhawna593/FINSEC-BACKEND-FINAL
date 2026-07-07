package com.ds.app.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CompanyDepartmentRequestDTO {

    @NotBlank(message = "Department name is required")
    private String name;

    private String code;

    private String status = "ACTIVE";
}
