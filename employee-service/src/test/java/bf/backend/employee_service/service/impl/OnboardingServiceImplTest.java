package bf.backend.employee_service.service.impl;

import bf.backend.employee_service.client.ApplicationServiceClient;
import bf.backend.employee_service.dto.request.*;
import bf.backend.employee_service.entity.*;
import bf.backend.employee_service.exception.ResourceNotFoundException;
import bf.backend.employee_service.exception.ValidationException;
import bf.backend.employee_service.kafka.event.EmailEvent;
import bf.backend.employee_service.kafka.producer.EmployeeEventPublisher;
import bf.backend.employee_service.repository.EmployeeRepository;
import bf.backend.employee_service.repository.OnboardingApplicationRepository;
import bf.backend.employee_service.repository.PersonalDocumentRepository;
import bf.backend.employee_service.repository.VisaStatusRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import bf.backend.employee_service.service.FileStorageService;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OnboardingServiceImplTest {

    private static final Long USER_ID = 1L;
    private static final String EMPLOYEE_ID = "10";
    private static final String APP_ID = "100";

    @Mock private EmployeeRepository employeeRepository;
    @Mock private OnboardingApplicationRepository onboardingApplicationRepository;
    @Mock private PersonalDocumentRepository personalDocumentRepository;
    @Mock private VisaStatusRepository visaStatusRepository;
    @Mock private EmployeeEventPublisher employeeEventPublisher;
    @Mock private FileStorageService fileStorageService;
    @Mock private ApplicationServiceClient applicationServiceClient;

    @InjectMocks
    private OnboardingServiceImpl service;

    private Employee employee;

    @BeforeEach
    void setUp() {
        setAuth(USER_ID, "EMPLOYEE");
        employee = buildEmployee();
    }

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    // ── getMyApplication ─────────────────────────────────────────────────────

    @Test
    void getMyApplication_returnsExistingApplication() {
        OnboardingApplication app = buildApp(ApplicationStatus.NOT_STARTED);
        when(employeeRepository.findByUserId(USER_ID)).thenReturn(Optional.of(employee));
        when(onboardingApplicationRepository.findFirstByEmployeeIdOrderByCreatedAtDesc(EMPLOYEE_ID))
                .thenReturn(Optional.of(app));

        var result = service.getMyApplication();

        assertThat(result.status()).isEqualTo(ApplicationStatus.NOT_STARTED);
    }

    @Test
    void getMyApplication_throwsWhenNoApplication() {
        when(employeeRepository.findByUserId(USER_ID)).thenReturn(Optional.of(employee));
        when(onboardingApplicationRepository.findFirstByEmployeeIdOrderByCreatedAtDesc(EMPLOYEE_ID))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getMyApplication())
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ── startApplication ─────────────────────────────────────────────────────

    @Test
    void startApplication_returnsExistingApplicationWhenPresent() {
        OnboardingApplication app = buildApp(ApplicationStatus.NOT_STARTED);
        when(employeeRepository.findByUserId(USER_ID)).thenReturn(Optional.of(employee));
        when(onboardingApplicationRepository.findFirstByEmployeeIdOrderByCreatedAtDesc(EMPLOYEE_ID))
                .thenReturn(Optional.of(app));

        var result = service.startApplication();

        assertThat(result.employeeId()).isEqualTo(EMPLOYEE_ID);
        verify(onboardingApplicationRepository, never()).save(any());
    }

    @Test
    void startApplication_createsEmployeeAndApplicationWhenNoneExist() {
        OnboardingApplication newApp = buildApp(ApplicationStatus.NOT_STARTED);
        when(employeeRepository.findByUserId(USER_ID)).thenReturn(Optional.empty());
        when(employeeRepository.save(any(Employee.class))).thenReturn(employee);
        when(onboardingApplicationRepository.findFirstByEmployeeIdOrderByCreatedAtDesc(EMPLOYEE_ID))
                .thenReturn(Optional.empty());
        when(onboardingApplicationRepository.save(any(OnboardingApplication.class))).thenReturn(newApp);

        var result = service.startApplication();

        assertThat(result).isNotNull();
        verify(employeeRepository).save(any(Employee.class));
        verify(onboardingApplicationRepository).save(any(OnboardingApplication.class));
    }

    // ── listPendingApplications ───────────────────────────────────────────────

    @Test
    void listPendingApplications_returnsOnlyPendingApplications() {
        OnboardingApplication pending = buildApp(ApplicationStatus.PENDING);
        when(onboardingApplicationRepository.findByStatus(ApplicationStatus.PENDING))
                .thenReturn(List.of(pending));

        var result = service.listPendingApplications();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).status()).isEqualTo(ApplicationStatus.PENDING);
    }

    // ── reviewApplication ────────────────────────────────────────────────────

    @Test
    void reviewApplication_approvesAndEmitsNotification() {
        setAuth(USER_ID, "HR");
        OnboardingApplication app = buildApp(ApplicationStatus.PENDING);

        when(onboardingApplicationRepository.findById(APP_ID)).thenReturn(Optional.of(app));
        when(onboardingApplicationRepository.save(app)).thenReturn(app);
        when(employeeRepository.findById(EMPLOYEE_ID)).thenReturn(Optional.of(employee));

        var req = new ReviewApplicationRequest(ApplicationStatus.APPROVED, "Looks good");
        service.reviewApplication(APP_ID, req);

        assertThat(app.getStatus()).isEqualTo(ApplicationStatus.APPROVED);

        ArgumentCaptor<EmailEvent> captor = ArgumentCaptor.forClass(EmailEvent.class);
        verify(employeeEventPublisher).publishEmailEvent(captor.capture());
        assertThat(captor.getValue().to()).isEqualTo("alice@example.com");
        assertThat(captor.getValue().subject()).isEqualTo("Your onboarding application has been approved");
    }

    @Test
    void reviewApplication_rejectsAndEmitsNotification() {
        setAuth(USER_ID, "HR");
        OnboardingApplication app = buildApp(ApplicationStatus.PENDING);

        when(onboardingApplicationRepository.findById(APP_ID)).thenReturn(Optional.of(app));
        when(onboardingApplicationRepository.save(app)).thenReturn(app);
        when(employeeRepository.findById(EMPLOYEE_ID)).thenReturn(Optional.of(employee));

        var req = new ReviewApplicationRequest(ApplicationStatus.REJECTED, "Missing docs");
        service.reviewApplication(APP_ID, req);

        assertThat(app.getStatus()).isEqualTo(ApplicationStatus.REJECTED);

        ArgumentCaptor<EmailEvent> captor = ArgumentCaptor.forClass(EmailEvent.class);
        verify(employeeEventPublisher).publishEmailEvent(captor.capture());
        assertThat(captor.getValue().subject()).isEqualTo("Your onboarding application requires updates");
        assertThat(captor.getValue().body()).contains("Missing docs");
    }

    @Test
    void reviewApplication_throwsWhenApplicationNotFound() {
        when(onboardingApplicationRepository.findById(APP_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.reviewApplication(APP_ID,
                new ReviewApplicationRequest(ApplicationStatus.APPROVED, null)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void reviewApplication_throwsWhenApplicationNotPending() {
        OnboardingApplication app = buildApp(ApplicationStatus.APPROVED);
        when(onboardingApplicationRepository.findById(APP_ID)).thenReturn(Optional.of(app));

        assertThatThrownBy(() -> service.reviewApplication(APP_ID,
                new ReviewApplicationRequest(ApplicationStatus.APPROVED, null)))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("PENDING");
    }

    @Test
    void reviewApplication_throwsForInvalidReviewStatus() {
        OnboardingApplication app = buildApp(ApplicationStatus.PENDING);
        when(onboardingApplicationRepository.findById(APP_ID)).thenReturn(Optional.of(app));

        assertThatThrownBy(() -> service.reviewApplication(APP_ID,
                new ReviewApplicationRequest(ApplicationStatus.NOT_STARTED, null)))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("APPROVED or REJECTED");
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    private Employee buildEmployee() {
        Employee e = new Employee();
        e.setId(EMPLOYEE_ID);
        e.setUserId(USER_ID);
        e.setFirstName("Alice");
        e.setLastName("Smith");
        e.setEmail("alice@example.com");
        e.setCitizenshipStatus(CitizenshipStatus.CITIZEN);
        return e;
    }

    private OnboardingApplication buildApp(ApplicationStatus status) {
        OnboardingApplication app = new OnboardingApplication();
        app.setId(APP_ID);
        app.setEmployeeId(employee.getId());
        app.setStatus(status);
        return app;
    }

    private void setAuth(Long userId, String role) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        userId.toString(), null,
                        List.of(new SimpleGrantedAuthority("ROLE_" + role))));
    }

    private void setAuthWithEmail(Long userId, String role, String email) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        userId.toString(), email,
                        List.of(new SimpleGrantedAuthority("ROLE_" + role))));
    }

    private OnboardingApplicationRequest buildCitizenRequest() {
        AddressRequest address = new AddressRequest(AddressType.PRIMARY, "123 Main St", null, "City", "CA", "90210");
        ContactRequest ref = new ContactRequest(ContactType.REFERENCE, "John", "Doe", null, "1234567890", null, "john@example.com", "Manager", null);
        ContactRequest em = new ContactRequest(ContactType.EMERGENCY, "Jane", "Doe", null, "0987654321", null, "jane@example.com", "Sister", null);
        return new OnboardingApplicationRequest(
                "Alice", "Smith", null, null, "alice@example.com", "1234567890", null,
                Gender.FEMALE, "123-45-6789", LocalDate.of(1990, 1, 1),
                CitizenshipStatus.CITIZEN, null, null, address, ref, List.of(em), null);
    }

    private OnboardingApplicationRequest buildNonResidentRequest() {
        AddressRequest address = new AddressRequest(AddressType.PRIMARY, "123 Main St", null, "City", "CA", "90210");
        ContactRequest ref = new ContactRequest(ContactType.REFERENCE, "John", "Doe", null, "1234567890", null, "john@example.com", "Manager", null);
        ContactRequest em = new ContactRequest(ContactType.EMERGENCY, "Jane", "Doe", null, "0987654321", null, "jane@example.com", "Sister", null);
        VisaInfoRequest visa = new VisaInfoRequest(VisaType.H1B, null, LocalDate.of(2024, 1, 1), LocalDate.of(2027, 1, 1));
        return new OnboardingApplicationRequest(
                "Alice", "Smith", null, null, "alice@example.com", "1234567890", null,
                Gender.FEMALE, "123-45-6789", LocalDate.of(1990, 1, 1),
                CitizenshipStatus.NON_RESIDENT, null, null, address, ref, List.of(em), visa);
    }

    // ── startApplication (email update) ──────────────────────────────────────

    @Test
    void startApplication_updatesPlaceholderEmailFromJwt() {
        employee.setEmail("pending_1@onboarding.local");
        OnboardingApplication app = buildApp(ApplicationStatus.NOT_STARTED);
        setAuthWithEmail(USER_ID, "EMPLOYEE", "real@example.com");

        when(employeeRepository.findByUserId(USER_ID)).thenReturn(Optional.of(employee));
        when(onboardingApplicationRepository.findFirstByEmployeeIdOrderByCreatedAtDesc(EMPLOYEE_ID))
                .thenReturn(Optional.of(app));

        service.startApplication();

        assertThat(employee.getEmail()).isEqualTo("real@example.com");
        verify(employeeRepository).save(employee);
    }

    @Test
    void startApplication_doesNotOverwriteRealEmail() {
        OnboardingApplication app = buildApp(ApplicationStatus.NOT_STARTED);
        setAuthWithEmail(USER_ID, "EMPLOYEE", "other@example.com");

        when(employeeRepository.findByUserId(USER_ID)).thenReturn(Optional.of(employee));
        when(onboardingApplicationRepository.findFirstByEmployeeIdOrderByCreatedAtDesc(EMPLOYEE_ID))
                .thenReturn(Optional.of(app));

        service.startApplication();

        assertThat(employee.getEmail()).isEqualTo("alice@example.com");
        verify(employeeRepository, never()).save(any());
    }

    // ── submitApplication ─────────────────────────────────────────────────────

    @Test
    void submitApplication_throwsWhenAlreadyPending() {
        OnboardingApplication app = buildApp(ApplicationStatus.PENDING);
        when(employeeRepository.findByUserId(USER_ID)).thenReturn(Optional.of(employee));
        when(onboardingApplicationRepository.findFirstByEmployeeIdOrderByCreatedAtDesc(EMPLOYEE_ID))
                .thenReturn(Optional.of(app));

        assertThatThrownBy(() -> service.submitApplication(buildCitizenRequest()))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("already pending");
    }

    @Test
    void submitApplication_throwsWhenAlreadyApproved() {
        OnboardingApplication app = buildApp(ApplicationStatus.APPROVED);
        when(employeeRepository.findByUserId(USER_ID)).thenReturn(Optional.of(employee));
        when(onboardingApplicationRepository.findFirstByEmployeeIdOrderByCreatedAtDesc(EMPLOYEE_ID))
                .thenReturn(Optional.of(app));

        assertThatThrownBy(() -> service.submitApplication(buildCitizenRequest()))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("already been approved");
    }

    @Test
    void submitApplication_throwsWhenNoApplicationExists() {
        when(employeeRepository.findByUserId(USER_ID)).thenReturn(Optional.of(employee));
        when(onboardingApplicationRepository.findFirstByEmployeeIdOrderByCreatedAtDesc(EMPLOYEE_ID))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.submitApplication(buildCitizenRequest()))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void submitApplication_throwsWhenReferenceContactMissing() {
        OnboardingApplication app = buildApp(ApplicationStatus.NOT_STARTED);
        when(employeeRepository.findByUserId(USER_ID)).thenReturn(Optional.of(employee));
        when(onboardingApplicationRepository.findFirstByEmployeeIdOrderByCreatedAtDesc(EMPLOYEE_ID))
                .thenReturn(Optional.of(app));

        AddressRequest address = new AddressRequest(AddressType.PRIMARY, "123 Main St", null, "City", "CA", "90210");
        ContactRequest em = new ContactRequest(ContactType.EMERGENCY, "Jane", "Doe", null, "0987654321", null, null, "Sister", null);
        var req = new OnboardingApplicationRequest(
                "Alice", "Smith", null, null, "alice@example.com", "1234567890", null,
                Gender.FEMALE, "123-45-6789", LocalDate.of(1990, 1, 1),
                CitizenshipStatus.CITIZEN, null, null, address, null, List.of(em), null);

        assertThatThrownBy(() -> service.submitApplication(req))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("reference contact");
    }

    @Test
    void submitApplication_citizenSuccessfulSubmit() {
        OnboardingApplication app = buildApp(ApplicationStatus.NOT_STARTED);
        when(employeeRepository.findByUserId(USER_ID)).thenReturn(Optional.of(employee));
        when(onboardingApplicationRepository.findFirstByEmployeeIdOrderByCreatedAtDesc(EMPLOYEE_ID))
                .thenReturn(Optional.of(app));
        when(visaStatusRepository.findByEmployeeId(EMPLOYEE_ID)).thenReturn(List.of());
        when(employeeRepository.save(employee)).thenReturn(employee);
        when(onboardingApplicationRepository.save(app)).thenReturn(app);

        service.submitApplication(buildCitizenRequest());

        assertThat(app.getStatus()).isEqualTo(ApplicationStatus.PENDING);
        verify(employeeRepository).save(employee);
        verify(onboardingApplicationRepository).save(app);
    }

    @Test
    void submitApplication_nonResidentSuccessfulSubmit() {
        employee.setCitizenshipStatus(CitizenshipStatus.NON_RESIDENT);
        OnboardingApplication app = buildApp(ApplicationStatus.NOT_STARTED);
        PersonalDocument workAuth = new PersonalDocument();
        workAuth.setDocumentType(DocumentType.WORK_AUTH);
        workAuth.setEmployeeId(EMPLOYEE_ID);

        when(employeeRepository.findByUserId(USER_ID)).thenReturn(Optional.of(employee));
        when(onboardingApplicationRepository.findFirstByEmployeeIdOrderByCreatedAtDesc(EMPLOYEE_ID))
                .thenReturn(Optional.of(app));
        when(visaStatusRepository.findByEmployeeId(EMPLOYEE_ID)).thenReturn(List.of());
        when(personalDocumentRepository.findByEmployeeIdOrderByCreatedAtDesc(EMPLOYEE_ID))
                .thenReturn(List.of(workAuth));
        when(employeeRepository.save(employee)).thenReturn(employee);
        when(onboardingApplicationRepository.save(app)).thenReturn(app);

        service.submitApplication(buildNonResidentRequest());

        assertThat(app.getStatus()).isEqualTo(ApplicationStatus.PENDING);
        verify(visaStatusRepository).save(any(VisaStatus.class));
    }

    @Test
    void submitApplication_nonResidentThrowsWhenVisaInfoMissing() {
        employee.setCitizenshipStatus(CitizenshipStatus.NON_RESIDENT);
        OnboardingApplication app = buildApp(ApplicationStatus.NOT_STARTED);
        when(employeeRepository.findByUserId(USER_ID)).thenReturn(Optional.of(employee));
        when(onboardingApplicationRepository.findFirstByEmployeeIdOrderByCreatedAtDesc(EMPLOYEE_ID))
                .thenReturn(Optional.of(app));

        AddressRequest address = new AddressRequest(AddressType.PRIMARY, "123 Main St", null, "City", "CA", "90210");
        ContactRequest ref = new ContactRequest(ContactType.REFERENCE, "John", "Doe", null, "1234567890", null, "john@example.com", "Manager", null);
        ContactRequest em = new ContactRequest(ContactType.EMERGENCY, "Jane", "Doe", null, "0987654321", null, null, "Sister", null);
        var req = new OnboardingApplicationRequest(
                "Alice", "Smith", null, null, "alice@example.com", "1234567890", null,
                Gender.FEMALE, "123-45-6789", LocalDate.of(1990, 1, 1),
                CitizenshipStatus.NON_RESIDENT, null, null, address, ref, List.of(em), null);

        assertThatThrownBy(() -> service.submitApplication(req))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Visa information");
    }

    @Test
    void submitApplication_throwsWhenDriverLicenseDocNotUploaded() {
        OnboardingApplication app = buildApp(ApplicationStatus.NOT_STARTED);
        when(employeeRepository.findByUserId(USER_ID)).thenReturn(Optional.of(employee));
        when(onboardingApplicationRepository.findFirstByEmployeeIdOrderByCreatedAtDesc(EMPLOYEE_ID))
                .thenReturn(Optional.of(app));
        when(visaStatusRepository.findByEmployeeId(EMPLOYEE_ID)).thenReturn(List.of());
        when(personalDocumentRepository.findByEmployeeIdOrderByCreatedAtDesc(EMPLOYEE_ID)).thenReturn(List.of());

        AddressRequest address = new AddressRequest(AddressType.PRIMARY, "123 Main St", null, "City", "CA", "90210");
        ContactRequest ref = new ContactRequest(ContactType.REFERENCE, "John", "Doe", null, "1234567890", null, "john@example.com", "Manager", null);
        ContactRequest em = new ContactRequest(ContactType.EMERGENCY, "Jane", "Doe", null, "0987654321", null, null, "Sister", null);
        var req = new OnboardingApplicationRequest(
                "Alice", "Smith", null, null, "alice@example.com", "1234567890", null,
                Gender.FEMALE, "123-45-6789", LocalDate.of(1990, 1, 1),
                CitizenshipStatus.CITIZEN, "DL123456", null,
                address, ref, List.of(em), null);

        assertThatThrownBy(() -> service.submitApplication(req))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("driver");
    }

    @Test
    void submitApplication_nonResidentThrowsWhenWorkAuthDocMissing() {
        employee.setCitizenshipStatus(CitizenshipStatus.NON_RESIDENT);
        OnboardingApplication app = buildApp(ApplicationStatus.NOT_STARTED);
        when(employeeRepository.findByUserId(USER_ID)).thenReturn(Optional.of(employee));
        when(onboardingApplicationRepository.findFirstByEmployeeIdOrderByCreatedAtDesc(EMPLOYEE_ID))
                .thenReturn(Optional.of(app));
        when(visaStatusRepository.findByEmployeeId(EMPLOYEE_ID)).thenReturn(List.of());
        when(personalDocumentRepository.findByEmployeeIdOrderByCreatedAtDesc(EMPLOYEE_ID)).thenReturn(List.of());

        assertThatThrownBy(() -> service.submitApplication(buildNonResidentRequest()))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("work-authorisation");
    }

    // ── addComment ────────────────────────────────────────────────────────────

    @Test
    void addComment_addsCommentToApplication() {
        OnboardingApplication app = buildApp(ApplicationStatus.PENDING);
        when(onboardingApplicationRepository.findById(APP_ID)).thenReturn(Optional.of(app));
        when(onboardingApplicationRepository.save(app)).thenReturn(app);

        var result = service.addComment(APP_ID, new AddCommentRequest("Looks good"));

        assertThat(result.content()).isEqualTo("Looks good");
        assertThat(app.getComments()).hasSize(1);
    }

    @Test
    void addComment_throwsWhenApplicationNotFound() {
        when(onboardingApplicationRepository.findById(APP_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.addComment(APP_ID, new AddCommentRequest("comment")))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ── getHrOnboardingProfile ────────────────────────────────────────────────

    @Test
    void getHrOnboardingProfile_returnsProfileForEmployee() {
        when(employeeRepository.findById(EMPLOYEE_ID)).thenReturn(Optional.of(employee));

        var result = service.getHrOnboardingProfile(EMPLOYEE_ID);

        assertThat(result).isNotNull();
        assertThat(result.firstName()).isEqualTo("Alice");
    }

    @Test
    void getHrOnboardingProfile_throwsWhenEmployeeNotFound() {
        when(employeeRepository.findById(EMPLOYEE_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getHrOnboardingProfile(EMPLOYEE_ID))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
