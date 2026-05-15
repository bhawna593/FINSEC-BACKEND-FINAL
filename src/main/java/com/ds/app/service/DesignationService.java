package com.ds.app.service;

import com.ds.app.dto.request.DesignationRequestDTO;
import com.ds.app.dto.response.DesignationResponseDTO;
import com.ds.app.entity.Designation;
import java.util.List;

public interface DesignationService {

    DesignationResponseDTO create(DesignationRequestDTO req);

    DesignationResponseDTO update(Long id, DesignationRequestDTO req);

    List<DesignationResponseDTO> getAll();

    DesignationResponseDTO getById(Long id);

    Designation findOrThrow(Long id);
}
