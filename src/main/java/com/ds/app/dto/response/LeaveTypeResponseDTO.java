package com.ds.app.dto.response;



import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class LeaveTypeResponseDTO {

    private Long id;
    private String name;
    private Integer yearlyQuota;
    private Boolean unpaid;
    private LocalDate validTill;
}

