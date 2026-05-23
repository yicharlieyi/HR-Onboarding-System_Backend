package bf.backend.employee_service.service.impl;

import bf.backend.employee_service.dto.request.DocumentUploadMetadata;
import bf.backend.employee_service.dto.response.DocumentResponse;
import bf.backend.employee_service.entity.Employee;
import bf.backend.employee_service.entity.PersonalDocument;
import bf.backend.employee_service.exception.ResourceNotFoundException;
import bf.backend.employee_service.exception.UnauthorizedActionException;
import bf.backend.employee_service.exception.ValidationException;
import bf.backend.employee_service.mapper.DocumentMapper;
import bf.backend.employee_service.repository.EmployeeRepository;
import bf.backend.employee_service.repository.PersonalDocumentRepository;
import bf.backend.employee_service.service.DocumentService;
import bf.backend.employee_service.service.FileStorageService;
import bf.backend.employee_service.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.Duration;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DocumentServiceImpl implements DocumentService {

    private static final long MAX_FILE_SIZE = 10L * 1024 * 1024;
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "application/pdf", "image/jpeg", "image/png");

    private final EmployeeRepository employeeRepository;
    private final PersonalDocumentRepository personalDocumentRepository;
    private final FileStorageService fileStorageService;

    @Override
    @Transactional
    public DocumentResponse uploadDocument(MultipartFile file, DocumentUploadMetadata meta) {
        validateFile(file);
        Employee employee = findEmployeeByCurrentUser();

        String s3Key = fileStorageService.upload(file, "documents/" + employee.getId());

        PersonalDocument doc = DocumentMapper.toEntity(meta, s3Key, employee);
        return DocumentMapper.toResponse(personalDocumentRepository.save(doc));
    }

    @Override
    public DocumentResponse getDocumentById(Long documentId) {
        return DocumentMapper.toResponse(findDocumentWithAccess(documentId));
    }

    @Override
    public List<DocumentResponse> getMyDocuments() {
        Employee employee = findEmployeeByCurrentUser();
        return personalDocumentRepository.findByEmployeeIdOrderByCreatedAtDesc(employee.getId())
                .stream()
                .map(DocumentMapper::toResponse)
                .toList();
    }

    @Override
    public List<DocumentResponse> getDocumentsByEmployeeId(Long employeeId) {
        if (!SecurityUtils.isHr()) {
            Employee current = findEmployeeByCurrentUser();
            if (!current.getId().equals(employeeId)) {
                throw new UnauthorizedActionException(
                        "Access denied to documents for employee: " + employeeId);
            }
        }
        return personalDocumentRepository.findByEmployeeIdOrderByCreatedAtDesc(employeeId)
                .stream()
                .map(DocumentMapper::toResponse)
                .toList();
    }

    @Override
    public byte[] downloadDocument(Long documentId) {
        PersonalDocument doc = findDocumentWithAccess(documentId);
        return fileStorageService.download(doc.getS3Key());
    }

    @Override
    public String getPresignedUrl(Long documentId) {
        PersonalDocument doc = findDocumentWithAccess(documentId);
        return fileStorageService.generatePresignedDownloadUrl(doc.getS3Key(), Duration.ofMinutes(15));
    }

    @Override
    @Transactional
    public DocumentResponse addHrComment(Long documentId, String comment) {
        PersonalDocument doc = personalDocumentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found: " + documentId));
        doc.setComment(comment);
        return DocumentMapper.toResponse(personalDocumentRepository.save(doc));
    }

    @Override
    @Transactional
    public void deleteDocument(Long documentId) {
        PersonalDocument doc = findDocumentWithAccess(documentId);
        fileStorageService.delete(doc.getS3Key());
        personalDocumentRepository.delete(doc);
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    private Employee findEmployeeByCurrentUser() {
        Long userId = SecurityUtils.getCurrentUserId();
        return employeeRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No employee profile found for current user."));
    }

    private PersonalDocument findDocumentWithAccess(Long documentId) {
        PersonalDocument doc = personalDocumentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found: " + documentId));
        if (!SecurityUtils.isHr()) {
            Employee current = findEmployeeByCurrentUser();
            if (!current.getId().equals(doc.getEmployee().getId())) {
                throw new UnauthorizedActionException("Access denied to document: " + documentId);
            }
        }
        return doc;
    }

    private static void validateFile(MultipartFile file) {
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new ValidationException(
                    "File size " + (file.getSize() / (1024 * 1024)) + " MB exceeds the 10 MB limit.");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw new ValidationException(
                    "Unsupported file type '" + contentType + "'. Only PDF, JPG, and PNG are allowed.");
        }
    }
}
