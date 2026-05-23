package com.example.applicationservice.controller;

import com.example.applicationservice.dto.request.DocumentUploadRequest;
import com.example.applicationservice.dto.response.DataResponse;
import com.example.applicationservice.dto.response.DocumentResponse;
import com.example.applicationservice.service.DocumentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService documentService;

    // Employee: upload a document
    @PreAuthorize("hasRole('EMPLOYEE')")
    @PostMapping
    public ResponseEntity<DataResponse> uploadDocument(@Valid @RequestBody DocumentUploadRequest request) {
        DocumentResponse response = documentService.uploadDocument(request);
        return ResponseEntity.ok(DataResponse.builder()
                .message("Document uploaded successfully")
                .data(response)
                .build());
    }

    // Employee + HR: get document by id
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'HR')")
    @GetMapping("/{id}")
    public ResponseEntity<DataResponse> getDocumentById(@PathVariable Integer id) {
        DocumentResponse response = documentService.getDocumentById(id);
        return ResponseEntity.ok(DataResponse.builder()
                .message("Document retrieved successfully")
                .data(response)
                .build());
    }

    // Employee + HR: get all documents by applicationId
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'HR')")
    @GetMapping("/application/{applicationId}")
    public ResponseEntity<DataResponse> getDocumentsByApplicationId(@PathVariable Integer applicationId) {
        List<DocumentResponse> response = documentService.getDocumentsByApplicationId(applicationId);
        return ResponseEntity.ok(DataResponse.builder()
                .message("Documents retrieved successfully")
                .data(response)
                .build());
    }

    // Employee + HR: get documents by applicationId and type
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'HR')")
    @GetMapping("/application/{applicationId}/type/{type}")
    public ResponseEntity<DataResponse> getDocumentsByApplicationIdAndType(@PathVariable Integer applicationId,
                                                                           @PathVariable String type) {
        List<DocumentResponse> response = documentService.getDocumentsByApplicationIdAndType(applicationId, type);
        return ResponseEntity.ok(DataResponse.builder()
                .message("Documents retrieved successfully")
                .data(response)
                .build());
    }

    // Employee: check all required documents before submission
    @PreAuthorize("hasRole('EMPLOYEE')")
    @GetMapping("/application/{applicationId}/check")
    public ResponseEntity<DataResponse> checkRequiredDocuments(@PathVariable Integer applicationId) {
        documentService.checkRequiredDocuments(applicationId);
        return ResponseEntity.ok(DataResponse.builder()
                .message("All required documents are uploaded")
                .data(null)
                .build());
    }
}