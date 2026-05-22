package bf.backend.employee_service.repository;

import bf.backend.employee_service.entity.VisaStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VisaStatusRepository extends JpaRepository<VisaStatus, Long> {

    Optional<VisaStatus> findByEmployeeIdAndActiveFlagTrue(Long employeeId);

    List<VisaStatus> findByEmployeeIdOrderByLastModificationDateDesc(Long employeeId);

    List<VisaStatus> findAllByActiveFlagTrue();
}
