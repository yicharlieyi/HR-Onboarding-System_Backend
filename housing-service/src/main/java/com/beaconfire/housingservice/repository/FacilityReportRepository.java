package com.beaconfire.housingservice.repository;

import com.beaconfire.housingservice.entity.FacilityReport;
import com.beaconfire.housingservice.entity.ReportStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FacilityReportRepository extends JpaRepository<FacilityReport, Long> {

    List<FacilityReport> findByFacilityId(Long facilityId);

    List<FacilityReport> findByEmployeeId(Long employeeId);

    List<FacilityReport> findByStatus(ReportStatus status);
}