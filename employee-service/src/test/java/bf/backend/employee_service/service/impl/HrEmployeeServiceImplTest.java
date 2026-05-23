package bf.backend.employee_service.service.impl;

import bf.backend.employee_service.entity.*;
import bf.backend.employee_service.repository.EmployeeRepository;
import bf.backend.employee_service.repository.OnboardingApplicationRepository;
import bf.backend.employee_service.repository.VisaStatusRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HrEmployeeServiceImplTest {

    @Mock private EmployeeRepository employeeRepository;
    @Mock private OnboardingApplicationRepository onboardingApplicationRepository;
    @Mock private VisaStatusRepository visaStatusRepository;

    @InjectMocks
    private HrEmployeeServiceImpl service;

    private Employee employee1;
    private Employee employee2;

    @BeforeEach
    void setUp() {
        employee1 = buildEmployee(10L, 1L, "Alice", "Smith");
        employee2 = buildEmployee(20L, 2L, "Bob", "Jones");
    }

    // ── listEmployees ────────────────────────────────────────────────────────

    @Test
    void listEmployees_returnsPagedResults() {
        List<Employee> employees = List.of(employee1, employee2);
        Page<Employee> page = new PageImpl<>(employees,
                PageRequest.of(0, 10, Sort.by("id").ascending()), 25L);

        when(employeeRepository.findAll(any(Pageable.class))).thenReturn(page);

        var result = service.listEmployees(0);

        assertThat(result.content()).hasSize(2);
        assertThat(result.totalElements()).isEqualTo(25L);
        assertThat(result.totalPages()).isEqualTo(3);
        assertThat(result.page()).isEqualTo(0);
    }

    @Test
    void listEmployees_secondPageReturnsCorrectOffset() {
        List<Employee> employees = List.of(employee2);
        Page<Employee> page = new PageImpl<>(employees,
                PageRequest.of(1, 10, Sort.by("id").ascending()), 11L);

        when(employeeRepository.findAll(any(Pageable.class))).thenReturn(page);

        var result = service.listEmployees(1);

        assertThat(result.content()).hasSize(1);
        assertThat(result.page()).isEqualTo(1);
        assertThat(result.totalPages()).isEqualTo(2);
    }

    @Test
    void listEmployees_emptyPageReturnsEmptyContent() {
        Page<Employee> emptyPage = new PageImpl<>(List.of(),
                PageRequest.of(0, 10, Sort.by("id").ascending()), 0L);

        when(employeeRepository.findAll(any(Pageable.class))).thenReturn(emptyPage);

        var result = service.listEmployees(0);

        assertThat(result.content()).isEmpty();
        assertThat(result.totalElements()).isEqualTo(0L);
    }

    // ── searchEmployees ───────────────────────────────────────────────────────

    @Test
    void searchEmployees_returnsMatchingEmployees() {
        Page<Employee> page = new PageImpl<>(List.of(employee1));
        when(employeeRepository.searchByName(eq("alice"), any(Pageable.class))).thenReturn(page);

        var result = service.searchEmployees("alice");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).firstName()).isEqualTo("Alice");
    }

    @Test
    void searchEmployees_returnsEmptyListWhenNoMatch() {
        Page<Employee> empty = new PageImpl<>(List.of());
        when(employeeRepository.searchByName(eq("zzz"), any(Pageable.class))).thenReturn(empty);

        var result = service.searchEmployees("zzz");

        assertThat(result).isEmpty();
    }

    // ── getApplicationTrackingItems ───────────────────────────────────────────

    @Test
    void getApplicationTrackingItems_combinesOnboardingAndStemOptItems() {
        OnboardingApplication pendingApp = buildOnboardingApp(100L, employee1, ApplicationStatus.PENDING);
        VisaStatus stemOptVisa = buildStemOptVisa(200L, employee2);

        when(onboardingApplicationRepository.findByStatus(ApplicationStatus.PENDING))
                .thenReturn(List.of(pendingApp));
        when(visaStatusRepository.findPendingStemOptReviews(
                eq(VisaType.F1_OPT_STEM), anyString(), eq(DocumentType.OPT_EAD)))
                .thenReturn(List.of(stemOptVisa));

        var result = service.getApplicationTrackingItems();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).applicationType()).isEqualTo("ONBOARDING");
        assertThat(result.get(0).status()).isEqualTo("PENDING");
        assertThat(result.get(1).applicationType()).isEqualTo("STEM_OPT_REVIEW");
        assertThat(result.get(1).status()).isEqualTo("AWAITING_REVIEW");
    }

    @Test
    void getApplicationTrackingItems_returnsEmptyWhenNothingPending() {
        when(onboardingApplicationRepository.findByStatus(ApplicationStatus.PENDING))
                .thenReturn(List.of());
        when(visaStatusRepository.findPendingStemOptReviews(any(), anyString(), any()))
                .thenReturn(List.of());

        var result = service.getApplicationTrackingItems();

        assertThat(result).isEmpty();
    }

    @Test
    void getApplicationTrackingItems_includesCorrectEmployeeNames() {
        OnboardingApplication pendingApp = buildOnboardingApp(100L, employee1, ApplicationStatus.PENDING);

        when(onboardingApplicationRepository.findByStatus(ApplicationStatus.PENDING))
                .thenReturn(List.of(pendingApp));
        when(visaStatusRepository.findPendingStemOptReviews(any(), anyString(), any()))
                .thenReturn(List.of());

        var result = service.getApplicationTrackingItems();

        assertThat(result.get(0).employeeName()).isEqualTo("Alice Smith");
        assertThat(result.get(0).employeeId()).isEqualTo(10L);
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    private Employee buildEmployee(Long id, Long userId, String firstName, String lastName) {
        Employee e = new Employee();
        e.setId(id);
        e.setUserId(userId);
        e.setFirstName(firstName);
        e.setLastName(lastName);
        e.setEmail(firstName.toLowerCase() + "@example.com");
        e.setCitizenshipStatus(CitizenshipStatus.CITIZEN);
        return e;
    }

    private OnboardingApplication buildOnboardingApp(Long id, Employee emp, ApplicationStatus status) {
        OnboardingApplication app = new OnboardingApplication();
        app.setId(id);
        app.setEmployee(emp);
        app.setStatus(status);
        app.setUpdatedAt(LocalDateTime.now());
        return app;
    }

    private VisaStatus buildStemOptVisa(Long id, Employee emp) {
        VisaStatus vs = new VisaStatus();
        vs.setId(id);
        vs.setEmployee(emp);
        vs.setVisaType(VisaType.F1_OPT_STEM);
        vs.setActiveFlag(true);
        return vs;
    }
}
