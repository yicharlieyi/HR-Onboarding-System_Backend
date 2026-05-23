package bf.backend.employee_service.repository;

import bf.backend.employee_service.entity.ApplicationStatus;
import bf.backend.employee_service.entity.OnboardingApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OnboardingApplicationRepository extends JpaRepository<OnboardingApplication, Long> {

    Optional<OnboardingApplication> findByEmployeeIdAndStatusNot(Long employeeId, ApplicationStatus status);

    Optional<OnboardingApplication> findFirstByEmployeeIdOrderByCreatedAtDesc(Long employeeId);

    List<OnboardingApplication> findByStatus(ApplicationStatus status);
}
