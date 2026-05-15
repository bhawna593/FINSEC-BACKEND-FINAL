package com.ds.app.serviceImpl;

import com.ds.app.dto.request.DesignationRequestDTO;
import com.ds.app.dto.response.DesignationResponseDTO;
import com.ds.app.entity.Designation;
import com.ds.app.exception.HrResourceNotFoundException;
import com.ds.app.repository.DesignationRepository;
import com.ds.app.service.DesignationService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class DesignationServiceImpl implements DesignationService {
	
	@Autowired 
	private DesignationRepository desigRepo;
	
	// Entity → Response DTO
	private DesignationResponseDTO toResponse(Designation d) {
		DesignationResponseDTO res = new DesignationResponseDTO();
		res.setDesigId(d.getDesigId());
		res.setDesignationName(d.getDesignationName());
		res.setLevel(d.getLevel());
		return res;
	}

	// -- Create -----
	@Override
	public DesignationResponseDTO create(DesignationRequestDTO req) {
		Designation designation = new Designation();
		designation.setDesignationName(req.getDesignationName());
		designation.setLevel(req.getLevel());
		return toResponse(desigRepo.save(designation));
	}

	// -- Update -----
	@Override
	public DesignationResponseDTO update(Long id, DesignationRequestDTO req) {
		Designation designation = findOrThrow(id);
		if (req.getDesignationName() != null) {
			designation.setDesignationName(req.getDesignationName());
		}
		if (req.getLevel() != null) {
			designation.setLevel(req.getLevel());
		}
		return toResponse(desigRepo.save(designation));
	}

	// -- Get All -----
	@Override
	public List<DesignationResponseDTO> getAll() {
		return desigRepo.findAll().stream()
				.map(this::toResponse)
				.collect(Collectors.toList());
	}

	// -- Get By ID -----
	@Override
	public DesignationResponseDTO getById(Long id) {
		return toResponse(findOrThrow(id));
	}

	// -- Internal Helper -----
	@Override
	public Designation findOrThrow(Long id) {
        return desigRepo.findById(id)
                .orElseThrow(() -> new HrResourceNotFoundException("Designation", id));
    }

}
