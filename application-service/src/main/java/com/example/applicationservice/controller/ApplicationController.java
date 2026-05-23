package com.example.applicationservice.controller;

import com.example.applicationservice.dto.request.ApplicationRequest;
import com.example.applicationservice.dto.request.ApplicationReviewRequest;
import com.example.applicationservice.dto.response.ApplicationResponse;
import com.example.applicationservice.dto.response.DataResponse;
import com.example.applicationservice.service.ApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/application")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;

    // Employee: submit a new application
    @PreAuthorize("hasRole('EMPLOYEE')")
    @PostMapping
    public ResponseEntity<DataResponse> createApplication(@Valid @RequestBody ApplicationRequest request) {
        ApplicationResponse response = applicationService.createApplication(request);
        return ResponseEntity.ok(DataResponse.builder()
                .message("Application created successfully")
                .data(response)
                .build());
    }

    // Employee + HR: get application by id
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'HR')")
    @GetMapping("/{id}")
    public ResponseEntity<DataResponse> getApplicationById(@PathVariable Integer id) {
        ApplicationResponse response = applicationService.getApplicationById(id);
        return ResponseEntity.ok(DataResponse.builder()
                .message("Application retrieved successfully")
                .data(response)
                .build());
    }

    // Employee: get all applications by employeeId
    @PreAuthorize("hasRole('EMPLOYEE')")
    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<DataResponse> getApplicationsByEmployeeId(@PathVariable Integer employeeId) {
        List<ApplicationResponse> response = applicationService.getApplicationsByEmployeeId(employeeId);
        return ResponseEntity.ok(DataResponse.builder()
                .message("Applications retrieved successfully")
                .data(response)
                .build());
    }

    // HR: get all applications
    @PreAuthorize("hasRole('HR')")
    @GetMapping
    public ResponseEntity<DataResponse> getAllApplications() {
        List<ApplicationResponse> response = applicationService.getAllApplications();
        return ResponseEntity.ok(DataResponse.builder()
                .message("All applications retrieved successfully")
                .data(response)
                .build());
    }

    // HR: get all applications by status
    @PreAuthorize("hasRole('HR')")
    @GetMapping("/status/{status}")
    public ResponseEntity<DataResponse> getApplicationsByStatus(@PathVariable String status) {
        List<ApplicationResponse> response = applicationService.getApplicationsByStatus(status);
        return ResponseEntity.ok(DataResponse.builder()
                .message("Applications retrieved successfully")
                .data(response)
                .build());
    }

    // HR: get all applications by type
    @PreAuthorize("hasRole('HR')")
    @GetMapping("/type/{applicationType}")
    public ResponseEntity<DataResponse> getApplicationsByType(@PathVariable String applicationType) {
        List<ApplicationResponse> response = applicationService.getApplicationsByType(applicationType);
        return ResponseEntity.ok(DataResponse.builder()
                .message("Applications retrieved successfully")
                .data(response)
                .build());
    }

    // HR: approve or reject an application
    @PreAuthorize("hasRole('HR')")
    @PutMapping("/{id}/review")
    public ResponseEntity<DataResponse> reviewApplication(@PathVariable Integer id,
                                                          @Valid @RequestBody ApplicationReviewRequest request) {
        ApplicationResponse response = applicationService.reviewApplication(id, request);
        return ResponseEntity.ok(DataResponse.builder()
                .message("Application reviewed successfully")
                .data(response)
                .build());
    }
}