package bf.backend.employee_service.entity;

import bf.backend.employee_service.util.SsnEncryptionConverter;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "employee")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, unique = true)
    private Long userId;

    @Column(name = "first_name", nullable = false, length = 50)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 50)
    private String lastName;

    @Column(name = "middle_name", length = 50)
    private String middleName;

    @Column(name = "preferred_name", length = 50)
    private String preferredName;

    @Column(name = "email", nullable = false, unique = true, length = 100)
    private String email;

    @Column(name = "cell_phone", length = 20)
    private String cellPhone;

    @Column(name = "alternate_phone", length = 20)
    private String alternatePhone;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender")
    private Gender gender;

    @Convert(converter = SsnEncryptionConverter.class)
    @Column(name = "ssn")
    private String ssn;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Column(name = "avatar_url", length = 500)
    private String avatarUrl = "/avatars/default.png";

    @Enumerated(EnumType.STRING)
    @Column(name = "citizenship_status", nullable = false)
    private CitizenshipStatus citizenshipStatus;

    @Column(name = "driver_license", length = 50)
    private String driverLicense;

    @Column(name = "driver_license_expiration")
    private LocalDate driverLicenseExpiration;

    @Column(name = "house_id")
    private Long houseId;

    @Column(name = "employment_start_date")
    private LocalDate employmentStartDate;

    @Column(name = "employment_end_date")
    private LocalDate employmentEndDate;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "employee", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Address> addresses = new ArrayList<>();

    @OneToMany(mappedBy = "employee", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Contact> contacts = new ArrayList<>();

    @OneToMany(mappedBy = "employee", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<VisaStatus> visaStatuses = new ArrayList<>();

    @OneToMany(mappedBy = "employee", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PersonalDocument> personalDocuments = new ArrayList<>();

    @OneToMany(mappedBy = "employee", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OnboardingApplication> onboardingApplications = new ArrayList<>();

    public void addAddress(Address address) {
        addresses.add(address);
        address.setEmployee(this);
    }

    public void removeAddress(Address address) {
        addresses.remove(address);
        address.setEmployee(null);
    }

    public void addContact(Contact contact) {
        contacts.add(contact);
        contact.setEmployee(this);
    }

    public void removeContact(Contact contact) {
        contacts.remove(contact);
        contact.setEmployee(null);
    }

    public void addVisaStatus(VisaStatus visaStatus) {
        visaStatuses.add(visaStatus);
        visaStatus.setEmployee(this);
    }

    public void removeVisaStatus(VisaStatus visaStatus) {
        visaStatuses.remove(visaStatus);
        visaStatus.setEmployee(null);
    }

    public void addPersonalDocument(PersonalDocument document) {
        personalDocuments.add(document);
        document.setEmployee(this);
    }

    public void removePersonalDocument(PersonalDocument document) {
        personalDocuments.remove(document);
        document.setEmployee(null);
    }

    public void addOnboardingApplication(OnboardingApplication application) {
        onboardingApplications.add(application);
        application.setEmployee(this);
    }

    public void removeOnboardingApplication(OnboardingApplication application) {
        onboardingApplications.remove(application);
        application.setEmployee(null);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Employee other)) return false;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id == null ? 0 : id.hashCode();
    }

    @Override
    public String toString() {
        return "Employee{id=" + id
                + ", userId=" + userId
                + ", firstName='" + firstName + '\''
                + ", lastName='" + lastName + '\''
                + ", email='" + email + '\''
                + ", citizenshipStatus=" + citizenshipStatus
                + '}';
    }
}
