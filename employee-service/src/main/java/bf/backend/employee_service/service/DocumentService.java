package bf.backend.employee_service.service;

import bf.backend.employee_service.dto.request.DocumentUploadMetadata;
import bf.backend.employee_service.dto.response.DocumentResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface DocumentService {

    DocumentResponse uploadDocument(MultipartFile file, DocumentUploadMetadata meta);

    DocumentResponse getDocumentById(Long documentId);

    List<DocumentResponse> getMyDocuments();

    List<DocumentResponse> getDocumentsByEmployeeId(Long employeeId);

    byte[] downloadDocument(Long documentId);

    String getPresignedUrl(Long documentId);

    DocumentResponse addHrComment(Long documentId, String comment);

    void deleteDocument(Long documentId);
}
