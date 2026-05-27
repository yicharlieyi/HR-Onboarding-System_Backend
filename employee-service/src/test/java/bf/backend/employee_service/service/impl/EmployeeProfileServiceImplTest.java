package bf.backend.employee_service.service.impl;

import bf.backend.employee_service.dto.request.*;
import bf.backend.employee_service.service.FileStorageService;
import bf.backend.employee_service.entity.*;
import bf.backend.employee_service.exception.ResourceNotFoundException;
import bf.backend.employee_service.exception.UnauthorizedActionException;
import bf.backend.employee_service.repository.EmployeeRepository;
import bf.backend.employee_service.repository.OnboardingApplicationRepository;
import bf.backend.employee_service.repository.PersonalDocumentRepository;
import bf.backend.employee_service.repository.VisaStatusRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import java.time.Duration;
import java.time.LocalDate;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeProfileServiceImplTest {

    private static final Long USER_ID = 1L;
    private static final String EMPLOYEE_ID = "10";

    @Mock private EmployeeRepository employeeRepository;
    @Mock private VisaStatusRepository visaStatusRepository;
    @Mock private PersonalDocumentRepository personalDocumentRepository;
    @Mock private OnboardingApplicationRepository onboardingApplicationRepository;
    @Mock private FileStorageService fileStorageService;

    @InjectMocks
    private EmployeeProfileServiceImpl service;

    private Employee employee;

    @BeforeEach
    void setUp() {
        setAuth(USER_ID, "EMPLOYEE");
        employee = new Employee();
        employee.setId(EMPLOYEE_ID);
        employee.setUserId(USER_ID);
        employee.setFirstName("Alice");
        employee.setLastName("Smith");
        employee.setEmail("alice@example.com");
        employee.setCitizenshipStatus(CitizenshipStatus.CITIZEN);
    }

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void getMyProfile_returnsProfileForCurrentUser() {
        when(employeeRepository.findByUserId(USER_ID)).thenReturn(Optional.of(employee));

        var result = service.getMyProfile();

        assertThat(result).isNotNull();
        assertThat(result.firstName()).isEqualTo("Alice");
    }

    @Test
    void getMyProfile_throwsWhenEmployeeNotFound() {
        when(employeeRepository.findByUserId(USER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getMyProfile())
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getProfileById_allowsOwnerAccess() {
        when(employeeRepository.findById(EMPLOYEE_ID)).thenReturn(Optional.of(employee));

        var result = service.getProfileById(EMPLOYEE_ID);

        assertThat(result.lastName()).isEqualTo("Smith");
    }

    @Test
    void getProfileById_throwsForDifferentEmployee() {
        Employee other = new Employee();
        other.setId("99");
        other.setUserId(99L);
        other.setFirstName("Bob");
        other.setLastName("Jones");
        other.setEmail("bob@example.com");
        other.setCitizenshipStatus(CitizenshipStatus.CITIZEN);

        when(employeeRepository.findById("99")).thenReturn(Optional.of(other));

        assertThatThrownBy(() -> service.getProfileById("99"))
                .isInstanceOf(UnauthorizedActionException.class);
    }

    @Test
    void getProfileById_hrCanAccessAnyProfile() {
        setAuth(USER_ID, "HR");
        Employee other = new Employee();
        other.setId("99");
        other.setUserId(99L);
        other.setFirstName("Bob");
        other.setLastName("Jones");
        other.setEmail("bob@example.com");
        other.setCitizenshipStatus(CitizenshipStatus.CITIZEN);

        when(employeeRepository.findById("99")).thenReturn(Optional.of(other));

        var result = service.getProfileById("99");

        assertThat(result.firstName()).isEqualTo("Bob");
    }

    @Test
    void getProfileById_throwsWhenEmployeeNotFound() {
        when(employeeRepository.findById(EMPLOYEE_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getProfileById(EMPLOYEE_ID))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updateName_updatesAndSaves() {
        when(employeeRepository.findById(EMPLOYEE_ID)).thenReturn(Optional.of(employee));
        when(employeeRepository.save(employee)).thenReturn(employee);

        var req = new UpdateNameRequest("Carol", "Smith", null, "C");
        var result = service.updateName(EMPLOYEE_ID, req);

        assertThat(result.firstName()).isEqualTo("Carol");
        verify(employeeRepository).save(employee);
    }

    @Test
    void updateAddress_createsNewAddressWhenNoneMatches() {
        when(employeeRepository.findById(EMPLOYEE_ID)).thenReturn(Optional.of(employee));
        when(employeeRepository.save(employee)).thenReturn(employee);

        var req = new UpdateAddressRequest(AddressType.PRIMARY, "123 Main St", null, "City", "CA", "90210");
        service.updateAddress(EMPLOYEE_ID, req);

        assertThat(employee.getAddresses()).hasSize(1);
        assertThat(employee.getAddresses().get(0).getAddressLine1()).isEqualTo("123 Main St");
    }

    @Test
    void updateAddress_updatesExistingMatchingAddress() {
        Address existing = new Address();
        existing.setType(AddressType.PRIMARY);
        existing.setAddressLine1("Old St");
        employee.addAddress(existing);

        when(employeeRepository.findById(EMPLOYEE_ID)).thenReturn(Optional.of(employee));
        when(employeeRepository.save(employee)).thenReturn(employee);

        var req = new UpdateAddressRequest(AddressType.PRIMARY, "New Ave", null, "City", "CA", "90210");
        service.updateAddress(EMPLOYEE_ID, req);

        assertThat(employee.getAddresses()).hasSize(1);
        assertThat(employee.getAddresses().get(0).getAddressLine1()).isEqualTo("New Ave");
    }

    @Test
    void updateContact_createsNewContactWhenNoneMatches() {
        when(employeeRepository.findById(EMPLOYEE_ID)).thenReturn(Optional.of(employee));
        when(employeeRepository.save(employee)).thenReturn(employee);

        var req = new UpdateContactRequest(
                ContactType.EMERGENCY, "Dave", "Doe", null,
                "555-0001", null, "dave@example.com", "Friend", null);
        service.updateContact(EMPLOYEE_ID, req);

        assertThat(employee.getContacts()).hasSize(1);
        assertThat(employee.getContacts().get(0).getFirstName()).isEqualTo("Dave");
    }

    private void setAuth(Long userId, String role) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        userId.toString(), null,
                        List.of(new SimpleGrantedAuthority("ROLE_" + role))));
    }

    // ── getFullProfileById ────────────────────────────────────────────────────

    @Test
    void getFullProfileById_hrCanViewAnyProfile() {
        setAuth(USER_ID, "HR");
        when(employeeRepository.findById(EMPLOYEE_ID)).thenReturn(Optional.of(employee));

        var result = service.getFullProfileById(EMPLOYEE_ID);

        assertThat(result).isNotNull();
        assertThat(result.firstName()).isEqualTo("Alice");
    }

    // ── updatePersonal ────────────────────────────────────────────────────────

    @Test
    void updatePersonal_updatesContactFields() {
        when(employeeRepository.findById(EMPLOYEE_ID)).thenReturn(Optional.of(employee));
        when(employeeRepository.save(employee)).thenReturn(employee);

        var req = new UpdatePersonalRequest("work@example.com", "personal@example.com", "1234567890", null, "0987654321", Gender.FEMALE, LocalDate.of(1990, 5, 15));
        var result = service.updatePersonal(EMPLOYEE_ID, req);

        assertThat(employee.getEmail()).isEqualTo("work@example.com");
        assertThat(employee.getPersonalEmail()).isEqualTo("personal@example.com");
        assertThat(employee.getCellPhone()).isEqualTo("1234567890");
        assertThat(result).isNotNull();
    }

    @Test
    void updatePersonal_throwsForUnauthorizedEmployee() {
        Employee other = new Employee();
        other.setId("99");
        other.setUserId(99L);
        other.setFirstName("Bob");
        other.setLastName("Jones");
        other.setEmail("bob@example.com");
        other.setCitizenshipStatus(CitizenshipStatus.CITIZEN);

        when(employeeRepository.findById("99")).thenReturn(Optional.of(other));

        assertThatThrownBy(() -> service.updatePersonal("99", new UpdatePersonalRequest("e@e.com", null, null, null, null, null, null)))
                .isInstanceOf(UnauthorizedActionException.class);
    }

    // ── addContact ────────────────────────────────────────────────────────────

    @Test
    void addContact_addsEmergencyContact() {
        when(employeeRepository.findById(EMPLOYEE_ID)).thenReturn(Optional.of(employee));
        when(employeeRepository.save(employee)).thenReturn(employee);

        var req = new ContactRequest(ContactType.EMERGENCY, "Jane", "Doe", null, "1234567890", null, "jane@example.com", "Sister", null);
        service.addContact(EMPLOYEE_ID, req);

        assertThat(employee.getContacts()).hasSize(1);
        assertThat(employee.getContacts().get(0).getType()).isEqualTo(ContactType.EMERGENCY);
    }

    @Test
    void addContact_throwsForNonEmergencyType() {
        when(employeeRepository.findById(EMPLOYEE_ID)).thenReturn(Optional.of(employee));

        var req = new ContactRequest(ContactType.REFERENCE, "John", "Doe", null, "1234567890", null, null, "Manager", null);

        assertThatThrownBy(() -> service.addContact(EMPLOYEE_ID, req))
                .isInstanceOf(bf.backend.employee_service.exception.ValidationException.class)
                .hasMessageContaining("EMERGENCY");
    }

    // ── updateContactById ─────────────────────────────────────────────────────

    @Test
    void updateContactById_updatesExistingContact() {
        Contact contact = new Contact();
        contact.setId("c1");
        contact.setType(ContactType.EMERGENCY);
        contact.setFirstName("Old");
        contact.setLastName("Name");
        employee.addContact(contact);

        when(employeeRepository.findById(EMPLOYEE_ID)).thenReturn(Optional.of(employee));
        when(employeeRepository.save(employee)).thenReturn(employee);

        var req = new ContactRequest(ContactType.EMERGENCY, "New", "Name", null, "1234567890", null, null, "Friend", null);
        service.updateContactById(EMPLOYEE_ID, "c1", req);

        assertThat(contact.getFirstName()).isEqualTo("New");
    }

    @Test
    void updateContactById_throwsWhenContactNotFound() {
        when(employeeRepository.findById(EMPLOYEE_ID)).thenReturn(Optional.of(employee));

        var req = new ContactRequest(ContactType.EMERGENCY, "New", "Name", null, "1234567890", null, null, "Friend", null);

        assertThatThrownBy(() -> service.updateContactById(EMPLOYEE_ID, "nonexistent", req))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ── deleteContactById ─────────────────────────────────────────────────────

    @Test
    void deleteContactById_removesContact() {
        Contact contact = new Contact();
        contact.setId("c1");
        contact.setType(ContactType.EMERGENCY);
        employee.addContact(contact);

        when(employeeRepository.findById(EMPLOYEE_ID)).thenReturn(Optional.of(employee));
        when(employeeRepository.save(employee)).thenReturn(employee);

        service.deleteContactById(EMPLOYEE_ID, "c1");

        assertThat(employee.getContacts()).isEmpty();
    }

    @Test
    void deleteContactById_throwsWhenContactNotFound() {
        when(employeeRepository.findById(EMPLOYEE_ID)).thenReturn(Optional.of(employee));

        assertThatThrownBy(() -> service.deleteContactById(EMPLOYEE_ID, "nonexistent"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ── updateContact ─────────────────────────────────────────────────────────

    @Test
    void updateContact_updatesExistingContactByType() {
        Contact existing = new Contact();
        existing.setType(ContactType.EMERGENCY);
        existing.setFirstName("Old");
        existing.setLastName("Name");
        employee.addContact(existing);

        when(employeeRepository.findById(EMPLOYEE_ID)).thenReturn(Optional.of(employee));
        when(employeeRepository.save(employee)).thenReturn(employee);

        var req = new UpdateContactRequest(ContactType.EMERGENCY, "Updated", "Name", null, "1234567890", null, null, "Friend", null);
        service.updateContact(EMPLOYEE_ID, req);

        assertThat(existing.getFirstName()).isEqualTo("Updated");
        assertThat(employee.getContacts()).hasSize(1);
    }

    // ── updateEmployment ──────────────────────────────────────────────────────

    @Test
    void updateEmployment_updatesFields() {
        when(employeeRepository.findById(EMPLOYEE_ID)).thenReturn(Optional.of(employee));
        when(employeeRepository.save(employee)).thenReturn(employee);

        var req = new UpdateEmploymentRequest(
                LocalDate.of(2024, 1, 1), null, "DL12345", LocalDate.of(2028, 1, 1), 7L);
        service.updateEmployment(EMPLOYEE_ID, req);

        assertThat(employee.getEmploymentStartDate()).isEqualTo(LocalDate.of(2024, 1, 1));
        assertThat(employee.getDriverLicense()).isEqualTo("DL12345");
        assertThat(employee.getHouseId()).isEqualTo(7L);
    }

    // ── uploadAvatar ──────────────────────────────────────────────────────────

    @Test
    void uploadAvatar_uploadsAndReturnsPresignedUrl() {
        employee.setAvatarUrl(null);
        MockMultipartFile file = new MockMultipartFile("file", "avatar.jpg", "image/jpeg", new byte[100]);
        when(employeeRepository.findById(EMPLOYEE_ID)).thenReturn(Optional.of(employee));
        when(fileStorageService.upload(file, "avatars/" + EMPLOYEE_ID)).thenReturn("avatars/10/uuid.jpg");
        when(fileStorageService.generatePresignedDownloadUrl(eq("avatars/10/uuid.jpg"), any(Duration.class)))
                .thenReturn("https://s3.example.com/avatars/presigned");

        String url = service.uploadAvatar(EMPLOYEE_ID, file);

        assertThat(url).isEqualTo("https://s3.example.com/avatars/presigned");
        assertThat(employee.getAvatarUrl()).isEqualTo("avatars/10/uuid.jpg");
        verify(employeeRepository).save(employee);
    }

    @Test
    void uploadAvatar_deletesOldS3AvatarBeforeUploading() {
        employee.setAvatarUrl("avatars/10/old-avatar.jpg");
        MockMultipartFile file = new MockMultipartFile("file", "new.jpg", "image/jpeg", new byte[100]);
        when(employeeRepository.findById(EMPLOYEE_ID)).thenReturn(Optional.of(employee));
        when(fileStorageService.upload(file, "avatars/" + EMPLOYEE_ID)).thenReturn("avatars/10/new.jpg");
        when(fileStorageService.generatePresignedDownloadUrl(anyString(), any(Duration.class)))
                .thenReturn("https://s3.example.com/new-presigned");

        service.uploadAvatar(EMPLOYEE_ID, file);

        verify(fileStorageService).delete("avatars/10/old-avatar.jpg");
    }
}
