package com.ds.app.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.ds.app.entity.AllocationHistory;
import com.ds.app.entity.Employee;
import com.ds.app.serviceImpl.ReportServiceImpl;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/finsecure/hr")
public class ReportController {

    @Autowired private ReportServiceImpl reportService;

    // all report endpoints — ADMIN view only, HR full access
    @PreAuthorize("hasAuthority('HR') or hasAuthority('ADMIN')")
    @GetMapping("/reports/summary")
    public ResponseEntity<Map<String, Long>> getSummary() {
        return ResponseEntity.ok(reportService.getSummary());
    }

    @PreAuthorize("hasAuthority('HR') or hasAuthority('ADMIN')")
    @GetMapping("/reports/group/company")
    public ResponseEntity<Map<String, Long>> groupByCompany() {
        return ResponseEntity.ok(reportService.countGroupByCompany());
    }

//    @PreAuthorize("hasAuthority('HR') or hasAuthority('ADMIN')")
//    @GetMapping("/reports/group/department/{companyId}")
//    public ResponseEntity<Map<String, Long>> groupByDepartment(@PathVariable Long) {
//        return ResponseEntity.ok(reportService.countGroupByDepartment());
//    }
//    //Change---------
    @PreAuthorize("hasAuthority('HR') or hasAuthority('Admin')")
    @GetMapping("/reports/group/department")
    public ResponseEntity <List<Map<String, Object>>> groupByDepartment(
            @RequestParam(required = false) Long companyId) {

        if (companyId == null) {
           
            return ResponseEntity.ok(reportService.countGroupByDepartment());
        }
       
        return ResponseEntity.ok(reportService.countGroupByDepartmentAndCompany(companyId));
       
    }
    
    
  
    
    @PreAuthorize("hasAuthority('HR') or hasAuthority('ADMIN')")
    @GetMapping("/reports/group/project")
    public ResponseEntity<List<Map<String, Object>>> groupByProject(
            @RequestParam(required = false) Long companyId,
            @RequestParam(required = false) Long departmentId) {

        return ResponseEntity.ok(
            reportService.countGroupByProject(companyId, departmentId)
        );
    }
    
    

    @PreAuthorize("hasAuthority('HR') or hasAuthority('ADMIN')")
    @GetMapping("/reports/group/type")
    public ResponseEntity<Map<String, Long>> groupByType() {
        return ResponseEntity.ok(reportService.countGroupByEmployeeType());
    }

    @PreAuthorize("hasAuthority('HR') or hasAuthority('ADMIN')")
    @GetMapping("/reports/group/status")
    public ResponseEntity<Map<String, Long>> groupByStatus() {
        return ResponseEntity.ok(reportService.countGroupByStatus());
    }

    @PreAuthorize("hasAuthority('HR') or hasAuthority('ADMIN')")
    @GetMapping("/reports/count/company/{companyId}")
    public ResponseEntity<Long> countByCompany(@PathVariable Long companyId) {
        return ResponseEntity.ok(reportService.countByCompany(companyId));
    }

    @PreAuthorize("hasAuthority('HR') or hasAuthority('ADMIN')")
    @GetMapping("/reports/count/department/{deptId}")
    public ResponseEntity<Long> countByDepartment(@PathVariable Long deptId) {
        return ResponseEntity.ok(reportService.countByDepartment(deptId));
    }
    
    @PreAuthorize("hasAuthority('HR') or hasAuthority('ADMIN')")
    @GetMapping("/reports/business")
    public ResponseEntity<Map<String, Map<String, List<String>>>> getCompanyPerspectiveReport() {
       
        return ResponseEntity.ok(reportService.getCompanyPerspectiveReport());
    }
    
 
    
}

