package bf.backend.employee_service.repository;

import bf.backend.employee_service.entity.DocumentType;
import bf.backend.employee_service.entity.PersonalDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PersonalDocumentRepository extends JpaRepository<PersonalDocument, Long> {

    List<PersonalDocument> findByEmployeeIdOrderByCreatedAtDesc(Long employeeId);

    List<PersonalDocument> findByEmployeeIdAndApplicationTypeOrderByCreatedAtDesc(
            Long employeeId, String applicationType);

    boolean existsByEmployeeIdAndApplicationTypeAndDocumentType(
            Long employeeId, String applicationType, DocumentType documentType);
}
