package bf.backend.employee_service.repository;

import bf.backend.employee_service.entity.DocumentFeedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DocumentFeedbackRepository extends JpaRepository<DocumentFeedback, Long> {
}
