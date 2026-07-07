package com.ds.app.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class DesignationRequestDTO {

    @NotBlank(message = "Designation name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String designationName;

    @NotNull(message = "Level is required")
    private Integer level = 1;

    // Optional: department this designation belongs to
    private Long departmentId;

}
