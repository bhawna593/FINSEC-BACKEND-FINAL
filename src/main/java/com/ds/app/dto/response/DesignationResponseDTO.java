package com.ds.app.dto.response;

import lombok.Data;

@Data
public class DesignationResponseDTO {

    private Long desigId;
    private String designationName;
    private Integer level;
    private Long companyId;
    private String companyName;
    private Long departmentId;
    private String departmentName;
}
