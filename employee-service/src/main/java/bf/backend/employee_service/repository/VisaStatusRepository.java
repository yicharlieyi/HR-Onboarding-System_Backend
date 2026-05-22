package bf.backend.employee_service.repository;

import bf.backend.employee_service.entity.DocumentType;
import bf.backend.employee_service.entity.VisaStatus;
import bf.backend.employee_service.entity.VisaType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VisaStatusRepository extends JpaRepository<VisaStatus, Long> {

    Optional<VisaStatus> findByEmployeeIdAndActiveFlagTrue(Long employeeId);

    List<VisaStatus> findByEmployeeIdOrderByLastModificationDateDesc(Long employeeId);

    List<VisaStatus> findAllByActiveFlagTrue();

    @Query("SELECT vs FROM VisaStatus vs " +
           "WHERE vs.visaType = :visaType " +
           "AND vs.activeFlag = true " +
           "AND EXISTS (" +
           "    SELECT 1 FROM PersonalDocument d " +
           "    WHERE d.employee.id = vs.employee.id " +
           "    AND d.applicationType = :appType " +
           "    AND d.documentType = :docType" +
           ")")
    List<VisaStatus> findPendingStemOptReviews(
            @Param("visaType") VisaType visaType,
            @Param("appType") String appType,
            @Param("docType") DocumentType docType);
}
