package com.beaconfire.housingservice.controller;

import com.beaconfire.housingservice.dto.FacilityReportRequest;
import com.beaconfire.housingservice.dto.FacilityReportResponse;
import com.beaconfire.housingservice.entity.ReportStatus;
import com.beaconfire.housingservice.service.FacilityReportService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/housing/reports")
public class FacilityReportController {

    private final FacilityReportService facilityReportService;

    public FacilityReportController(FacilityReportService facilityReportService) {
        this.facilityReportService = facilityReportService;
    }

    @PostMapping
    public FacilityReportResponse createFacilityReport(@Valid @RequestBody FacilityReportRequest request) {
        return facilityReportService.createFacilityReport(request);
    }

    @GetMapping
    public List<FacilityReportResponse> getAllFacilityReports() {
        return facilityReportService.getAllFacilityReports();
    }

    @GetMapping("/{id}")
    public FacilityReportResponse getFacilityReportById(@PathVariable Long id) {
        return facilityReportService.getFacilityReportById(id);
    }

    @GetMapping("/facility/{facilityId}")
    public List<FacilityReportResponse> getFacilityReportsByFacilityId(@PathVariable Long facilityId) {
        return facilityReportService.getFacilityReportsByFacilityId(facilityId);
    }

    @GetMapping("/employee/{employeeId}")
    public List<FacilityReportResponse> getFacilityReportsByEmployeeId(@PathVariable Long employeeId) {
        return facilityReportService.getFacilityReportsByEmployeeId(employeeId);
    }

    @GetMapping("/status/{status}")
    public List<FacilityReportResponse> getFacilityReportsByStatus(@PathVariable ReportStatus status) {
        return facilityReportService.getFacilityReportsByStatus(status);
    }

    @PutMapping("/{id}")
    public FacilityReportResponse updateFacilityReport(@PathVariable Long id,
                                                       @Valid @RequestBody FacilityReportRequest request) {
        return facilityReportService.updateFacilityReport(id, request);
    }

    @PutMapping("/{id}/status")
    public FacilityReportResponse updateFacilityReportStatus(@PathVariable Long id,
                                                             @RequestParam ReportStatus status) {
        return facilityReportService.updateFacilityReportStatus(id, status);
    }

    @DeleteMapping("/{id}")
    public String deleteFacilityReport(@PathVariable Long id) {
        facilityReportService.deleteFacilityReport(id);
        return "Facility report deleted successfully";
    }
}