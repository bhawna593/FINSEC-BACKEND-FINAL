package com.ds.app.controller;

import com.ds.app.dto.request.DesignationRequestDTO;
import com.ds.app.dto.response.DesignationResponseDTO;
import com.ds.app.serviceImpl.DesignationServiceImpl;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/finsecure/hr")
public class DesignationController {

    @Autowired private DesignationServiceImpl designationService;

    @PreAuthorize("hasAuthority('HR')")
    @PostMapping("/designation")
    public ResponseEntity<DesignationResponseDTO> createDesignation(@Valid @RequestBody DesignationRequestDTO req) {
        return new ResponseEntity<>(designationService.create(req), HttpStatus.CREATED);
    }

    @PreAuthorize("hasAuthority('HR') or hasAuthority('ADMIN')")
    @GetMapping("/designation")
    public ResponseEntity<List<DesignationResponseDTO>> getAllDesignations() {
        return ResponseEntity.ok(designationService.getAll());
    }

    @PreAuthorize("hasAuthority('HR') or hasAuthority('ADMIN')")
    @GetMapping("/designation/{id}")
    public ResponseEntity<DesignationResponseDTO> getDesignation(@PathVariable Long id) {
        return ResponseEntity.ok(designationService.getById(id));
    }

    @PreAuthorize("hasAuthority('HR')")
    @PutMapping("/designation/{id}")
    public ResponseEntity<DesignationResponseDTO> updateDesignation(@PathVariable Long id,
                                                  @Valid @RequestBody DesignationRequestDTO req) {
        return ResponseEntity.ok(designationService.update(id, req));
    }
}
