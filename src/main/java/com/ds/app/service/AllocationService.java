package com.ds.app.service;

import com.ds.app.dto.request.AllocationRequestDTO;
import com.ds.app.dto.request.DeallocationRequestDTO;
import com.ds.app.entity.AllocationHistory;
import java.util.List;

public interface AllocationService {
   //Older version to assign
	//String assign(AllocationRequestDTO req, Long performedByUserId);

	String deallocate(DeallocationRequestDTO req, Long performedByUserId);

	List<AllocationHistory> getHistory(Long employeeId);

	String deployToUnit(Long employeeId, Long companyId, Long deptId, Long performedByUserId);

	String assign(Long employeeId, Long projectId, Long performedByUserId);

	//-----------
	
}
