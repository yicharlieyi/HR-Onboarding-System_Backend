package bf.backend.employee_service.service.impl;

import bf.backend.employee_service.dto.request.OnboardingApplicationRequest;
import bf.backend.employee_service.dto.request.ReviewApplicationRequest;
import bf.backend.employee_service.dto.response.OnboardingApplicationResponse;
import bf.backend.employee_service.entity.*;
import bf.backend.employee_service.exception.ResourceNotFoundException;
import bf.backend.employee_service.exception.ValidationException;
import bf.backend.employee_service.kafka.event.NotificationEvent;
import bf.backend.employee_service.kafka.producer.EmployeeEventPublisher;
import bf.backend.employee_service.mapper.*;
import bf.backend.employee_service.repository.*;
import bf.backend.employee_service.service.OnboardingService;
import bf.backend.employee_service.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OnboardingServiceImpl implements OnboardingService {

    private final EmployeeRepository employeeRepository;
    private final OnboardingApplicationRepository onboardingApplicationRepository;
    private final PersonalDocumentRepository personalDocumentRepository;
    private final EmployeeEventPublisher employeeEventPublisher;

    // ── queries ──────────────────────────────────────────────────────────────

    @Override
    public OnboardingApplicationResponse getMyApplication() {
        Employee employee = findEmployeeByCurrentUser();
        return onboardingApplicationRepository
                .findFirstByEmployeeIdOrderByCreatedAtDesc(employee.getId())
                .map(OnboardingMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No onboarding application found. Call POST /employee/onboarding/start first."));
    }

    @Override
    public List<OnboardingApplicationResponse> listPendingApplications() {
        return onboardingApplicationRepository.findByStatus(ApplicationStatus.PENDING)
                .stream()
                .map(OnboardingMapper::toResponse)
                .toList();
    }

    // ── commands ─────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public OnboardingApplicationResponse startApplication() {
        Long userId = SecurityUtils.getCurrentUserId();

        Employee employee = employeeRepository.findByUserId(userId)
                .orElseGet(() -> {
                    Employee e = new Employee();
                    e.setUserId(userId);
                    // Placeholder values — all overwritten during submitApplication
                    e.setFirstName("PENDING");
                    e.setLastName("ONBOARDING");
                    e.setEmail("pending_" + userId + "@onboarding.local");
                    e.setCitizenshipStatus(CitizenshipStatus.CITIZEN);
                    return employeeRepository.save(e);
                });

        OnboardingApplication application = onboardingApplicationRepository
                .findFirstByEmployeeIdOrderByCreatedAtDesc(employee.getId())
                .orElseGet(() -> onboardingApplicationRepository.save(
                        OnboardingMapper.newApplication(employee)));

        return OnboardingMapper.toResponse(application);
    }

    @Override
    @Transactional
    public OnboardingApplicationResponse submitApplication(OnboardingApplicationRequest req) {
        Employee employee = findEmployeeByCurrentUser();
        OnboardingApplication application = onboardingApplicationRepository
                .findFirstByEmployeeIdOrderByCreatedAtDesc(employee.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No onboarding application found. Call POST /employee/onboarding/start first."));

        // ── status guard ─────────────────────────────────────────────────────
        if (application.getStatus() == ApplicationStatus.PENDING) {
            throw new ValidationException("Application is already pending review.");
        }
        if (application.getStatus() == ApplicationStatus.APPROVED) {
            throw new ValidationException("Application has already been approved.");
        }

        // ── personal info ────────────────────────────────────────────────────
        EmployeeMapper.applyOnboardingRequest(employee, req);

        // ── address (replace all) ────────────────────────────────────────────
        employee.getAddresses().clear();
        Address address = AddressMapper.toEntity(req.address(), employee);
        employee.addAddress(address);

        // ── contacts (replace all, enforce types) ────────────────────────────
        if (req.referenceContact() == null) {
            throw new ValidationException("Exactly one reference contact is required.");
        }
        employee.getContacts().clear();

        Contact ref = ContactMapper.toEntity(req.referenceContact(), employee);
        ref.setType(ContactType.REFERENCE);
        employee.addContact(ref);

        for (var emReq : req.emergencyContacts()) {
            Contact em = ContactMapper.toEntity(emReq, employee);
            em.setType(ContactType.EMERGENCY);
            employee.addContact(em);
        }

        // ── visa (citizenship-dependent) ─────────────────────────────────────
        if (employee.getCitizenshipStatus() == CitizenshipStatus.NON_RESIDENT) {
            if (req.visaInfo() == null) {
                throw new ValidationException("Visa information is required for non-residents.");
            }
            if (req.visaInfo().visaType() == VisaType.OTHER
                    && (req.visaInfo().visaTypeOther() == null
                        || req.visaInfo().visaTypeOther().isBlank())) {
                throw new ValidationException(
                        "visaTypeOther must be provided when visa type is OTHER.");
            }
            // Deactivate prior visa records, preserving history
            employee.getVisaStatuses().forEach(v -> v.setActiveFlag(false));
            employee.addVisaStatus(VisaStatusMapper.toEntity(req.visaInfo(), employee));
        } else {
            // CITIZEN / GREEN_CARD — deactivate any stale visa records
            employee.getVisaStatuses().forEach(v -> v.setActiveFlag(false));
        }

        // ── required document check ──────────────────────────────────────────
        validateRequiredDocuments(employee, req);

        // ── update application ───────────────────────────────────────────────
        application.setStatus(ApplicationStatus.PENDING);
        application.setSubmittedAt(LocalDateTime.now());

        employeeRepository.save(employee);
        return OnboardingMapper.toResponse(onboardingApplicationRepository.save(application));
    }

    @Override
    @Transactional
    public OnboardingApplicationResponse reviewApplication(Long applicationId,
                                                           ReviewApplicationRequest req) {
        OnboardingApplication application = onboardingApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Onboarding application not found: " + applicationId));

        if (application.getStatus() != ApplicationStatus.PENDING) {
            throw new ValidationException(
                    "Only PENDING applications can be reviewed. Current status: "
                            + application.getStatus());
        }

        if (req.status() != ApplicationStatus.APPROVED
                && req.status() != ApplicationStatus.REJECTED) {
            throw new ValidationException("Review status must be APPROVED or REJECTED.");
        }

        Long reviewerId = SecurityUtils.getCurrentUserId();
        application.setStatus(req.status());
        application.setReviewedAt(LocalDateTime.now());
        application.setReviewedBy(reviewerId);
        application.setHrFeedback(req.hrFeedback());

        OnboardingApplication saved = onboardingApplicationRepository.save(application);
        emitNotification(saved);
        return OnboardingMapper.toResponse(saved);
    }

    // ── private helpers ───────────────────────────────────────────────────────

    private Employee findEmployeeByCurrentUser() {
        Long userId = SecurityUtils.getCurrentUserId();
        return employeeRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No employee profile found for current user. "
                                + "Call POST /employee/onboarding/start first."));
    }

    private void validateRequiredDocuments(Employee employee, OnboardingApplicationRequest req) {
        Set<DocumentType> uploaded = personalDocumentRepository
                .findByEmployeeIdOrderByCreatedAtDesc(employee.getId())
                .stream()
                .map(PersonalDocument::getDocumentType)
                .collect(Collectors.toSet());

        if (req.driverLicense() != null && !req.driverLicense().isBlank()
                && !uploaded.contains(DocumentType.DRIVER_LICENSE)) {
            throw new ValidationException(
                    "A driver's licence document must be uploaded before submitting.");
        }

        if (employee.getCitizenshipStatus() == CitizenshipStatus.NON_RESIDENT
                && !uploaded.contains(DocumentType.WORK_AUTH)) {
            throw new ValidationException(
                    "A work-authorisation document must be uploaded before submitting.");
        }
    }

    private void emitNotification(OnboardingApplication application) {
        Employee employee = application.getEmployee();
        boolean approved = application.getStatus() == ApplicationStatus.APPROVED;

        employeeEventPublisher.publishNotificationEvent(new NotificationEvent(
                employee.getId(),
                employee.getEmail(),
                approved ? "ONBOARDING_APPROVED" : "ONBOARDING_REJECTED",
                approved
                        ? "Your onboarding application has been approved"
                        : "Your onboarding application requires updates",
                Map.of(
                        "employeeName", employee.getFirstName() + " " + employee.getLastName(),
                        "hrFeedback", Objects.requireNonNullElse(application.getHrFeedback(), "")
                ),
                System.currentTimeMillis()
        ));
    }
}
