package com.beaconfire.housingservice.controller;

import com.beaconfire.housingservice.dto.FacilityReportDetailRequest;
import com.beaconfire.housingservice.dto.FacilityReportDetailResponse;
import com.beaconfire.housingservice.service.FacilityReportDetailService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/housing/report-details")
public class FacilityReportDetailController {

    private final FacilityReportDetailService detailService;

    public FacilityReportDetailController(FacilityReportDetailService detailService) {
        this.detailService = detailService;
    }

    @PostMapping
    public FacilityReportDetailResponse createDetail(@Valid @RequestBody FacilityReportDetailRequest request) {
        return detailService.createDetail(request);
    }

    @GetMapping
    public List<FacilityReportDetailResponse> getAllDetails() {
        return detailService.getAllDetails();
    }

    @GetMapping("/{id}")
    public FacilityReportDetailResponse getDetailById(@PathVariable Long id) {
        return detailService.getDetailById(id);
    }

    @GetMapping("/report/{reportId}")
    public List<FacilityReportDetailResponse> getDetailsByReportId(@PathVariable Long reportId) {
        return detailService.getDetailsByReportId(reportId);
    }

    @GetMapping("/employee/{employeeId}")
    public List<FacilityReportDetailResponse> getDetailsByEmployeeId(@PathVariable Long employeeId) {
        return detailService.getDetailsByEmployeeId(employeeId);
    }

    @PutMapping("/{id}")
    public FacilityReportDetailResponse updateDetail(@PathVariable Long id,
                                                     @Valid @RequestBody FacilityReportDetailRequest request) {
        return detailService.updateDetail(id, request);
    }

    @DeleteMapping("/{id}")
    public String deleteDetail(@PathVariable Long id) {
        detailService.deleteDetail(id);
        return "Facility report detail deleted successfully";
    }
}