package com.ds.app.dto.request;

import java.time.LocalDate;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class LeaveTypeRequestDTO {
	 	
	
		@NotNull(message = "The Name of Leave type cannot be Null")
	    private String name;

	  
	    @NotNull(message = "The total allowance per year is required")
	    private Integer  yearlyQuota;
	    

	    private Boolean unpaid = Boolean.FALSE;    
	    
	    
	    private LocalDate validTill; 

	   
	       

	   

}





