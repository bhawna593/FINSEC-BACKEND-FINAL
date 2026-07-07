package com.ds.app.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CompanyProjectRequestDTO {

    @NotBlank(message = "Project name is required")
    private String name;

    private Long departmentId;

    private String status = "ACTIVE";

    private LocalDate startDate;

    private LocalDate endDate;
}
