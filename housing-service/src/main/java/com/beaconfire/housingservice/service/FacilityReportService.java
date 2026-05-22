package com.beaconfire.housingservice.service;

import com.beaconfire.housingservice.dto.FacilityReportRequest;
import com.beaconfire.housingservice.dto.FacilityReportResponse;
import com.beaconfire.housingservice.entity.FacilityReport;
import com.beaconfire.housingservice.entity.ReportStatus;
import com.beaconfire.housingservice.exception.ResourceNotFoundException;
import com.beaconfire.housingservice.repository.FacilityRepository;
import com.beaconfire.housingservice.repository.FacilityReportRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FacilityReportService {

    private final FacilityReportRepository facilityReportRepository;
    private final FacilityRepository facilityRepository;

    public FacilityReportService(FacilityReportRepository facilityReportRepository,
                                 FacilityRepository facilityRepository) {
        this.facilityReportRepository = facilityReportRepository;
        this.facilityRepository = facilityRepository;
    }

    public FacilityReportResponse createFacilityReport(FacilityReportRequest request) {
        if (!facilityRepository.existsById(request.getFacilityId())) {
            throw new ResourceNotFoundException("Facility not found with id: " + request.getFacilityId());
        }

        FacilityReport report = FacilityReport.builder()
                .facilityId(request.getFacilityId())
                .employeeId(request.getEmployeeId())
                .title(request.getTitle())
                .description(request.getDescription())
                .status(ReportStatus.OPEN)
                .build();

        FacilityReport savedReport = facilityReportRepository.save(report);
        return mapToFacilityReportResponse(savedReport);
    }

    public List<FacilityReportResponse> getAllFacilityReports() {
        return facilityReportRepository.findAll()
                .stream()
                .map(this::mapToFacilityReportResponse)
                .toList();
    }

    public FacilityReportResponse getFacilityReportById(Long id) {
        FacilityReport report = facilityReportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Facility report not found with id: " + id));

        return mapToFacilityReportResponse(report);
    }

    public List<FacilityReportResponse> getFacilityReportsByFacilityId(Long facilityId) {
        if (!facilityRepository.existsById(facilityId)) {
            throw new ResourceNotFoundException("Facility not found with id: " + facilityId);
        }

        return facilityReportRepository.findByFacilityId(facilityId)
                .stream()
                .map(this::mapToFacilityReportResponse)
                .toList();
    }

    public List<FacilityReportResponse> getFacilityReportsByEmployeeId(Long employeeId) {
        return facilityReportRepository.findByEmployeeId(employeeId)
                .stream()
                .map(this::mapToFacilityReportResponse)
                .toList();
    }

    public List<FacilityReportResponse> getFacilityReportsByStatus(ReportStatus status) {
        return facilityReportRepository.findByStatus(status)
                .stream()
                .map(this::mapToFacilityReportResponse)
                .toList();
    }

    public FacilityReportResponse updateFacilityReportStatus(Long id, ReportStatus status) {
        FacilityReport report = facilityReportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Facility report not found with id: " + id));

        report.setStatus(status);

        FacilityReport updatedReport = facilityReportRepository.save(report);
        return mapToFacilityReportResponse(updatedReport);
    }

    public FacilityReportResponse updateFacilityReport(Long id, FacilityReportRequest request) {
        FacilityReport report = facilityReportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Facility report not found with id: " + id));

        if (!facilityRepository.existsById(request.getFacilityId())) {
            throw new ResourceNotFoundException("Facility not found with id: " + request.getFacilityId());
        }

        report.setFacilityId(request.getFacilityId());
        report.setEmployeeId(request.getEmployeeId());
        report.setTitle(request.getTitle());
        report.setDescription(request.getDescription());

        FacilityReport updatedReport = facilityReportRepository.save(report);
        return mapToFacilityReportResponse(updatedReport);
    }

    public void deleteFacilityReport(Long id) {
        if (!facilityReportRepository.existsById(id)) {
            throw new ResourceNotFoundException("Facility report not found with id: " + id);
        }

        facilityReportRepository.deleteById(id);
    }

    private FacilityReportResponse mapToFacilityReportResponse(FacilityReport report) {
        return FacilityReportResponse.builder()
                .id(report.getId())
                .facilityId(report.getFacilityId())
                .employeeId(report.getEmployeeId())
                .title(report.getTitle())
                .description(report.getDescription())
                .status(report.getStatus())
                .createDate(report.getCreateDate())
                .lastModificationDate(report.getLastModificationDate())
                .build();
    }
}