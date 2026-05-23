package bf.backend.employee_service.mapper;

import bf.backend.employee_service.dto.request.OnboardingApplicationRequest;
import bf.backend.employee_service.dto.response.*;
import bf.backend.employee_service.entity.Employee;
import bf.backend.employee_service.util.SsnUtils;

public final class EmployeeMapper {

    private EmployeeMapper() {}

    public static EmployeeProfileResponse toProfileResponse(Employee e) {
        return new EmployeeProfileResponse(
                e.getId(),
                e.getUserId(),
                e.getFirstName(),
                e.getLastName(),
                e.getMiddleName(),
                e.getPreferredName(),
                e.getEmail(),
                e.getCellPhone(),
                e.getAlternatePhone(),
                e.getGender(),
                SsnUtils.maskSsn(e.getSsn()),
                e.getDateOfBirth(),
                e.getAvatarUrl(),
                e.getCitizenshipStatus(),
                e.getDriverLicense(),
                e.getDriverLicenseExpiration(),
                e.getHouseId(),
                e.getEmploymentStartDate(),
                e.getEmploymentEndDate(),
                e.getCreatedAt(),
                e.getAddresses().stream().map(AddressMapper::toResponse).toList(),
                e.getContacts().stream().map(ContactMapper::toResponse).toList(),
                e.getVisaStatuses().stream().map(VisaStatusMapper::toResponse).toList(),
                e.getPersonalDocuments().stream().map(DocumentMapper::toResponse).toList(),
                e.getOnboardingApplications().stream().map(OnboardingMapper::toResponse).toList()
        );
    }

    public static EmployeeFullProfileResponse toFullProfileResponse(Employee e) {
        return new EmployeeFullProfileResponse(
                e.getId(),
                e.getUserId(),
                e.getFirstName(),
                e.getLastName(),
                e.getMiddleName(),
                e.getPreferredName(),
                e.getEmail(),
                e.getCellPhone(),
                e.getAlternatePhone(),
                e.getGender(),
                e.getSsn(),
                e.getDateOfBirth(),
                e.getAvatarUrl(),
                e.getCitizenshipStatus(),
                e.getDriverLicense(),
                e.getDriverLicenseExpiration(),
                e.getHouseId(),
                e.getEmploymentStartDate(),
                e.getEmploymentEndDate(),
                e.getCreatedAt(),
                e.getAddresses().stream().map(AddressMapper::toResponse).toList(),
                e.getContacts().stream().map(ContactMapper::toResponse).toList(),
                e.getVisaStatuses().stream().map(VisaStatusMapper::toResponse).toList(),
                e.getPersonalDocuments().stream().map(DocumentMapper::toResponse).toList(),
                e.getOnboardingApplications().stream().map(OnboardingMapper::toResponse).toList()
        );
    }

    public static EmployeeSummaryResponse toSummary(Employee e) {
        VisaStatusResponse activeVisa = e.getVisaStatuses().stream()
                .filter(v -> Boolean.TRUE.equals(v.getActiveFlag()))
                .findFirst()
                .map(VisaStatusMapper::toResponse)
                .orElse(null);
        return new EmployeeSummaryResponse(
                e.getId(),
                e.getUserId(),
                e.getFirstName(),
                e.getLastName(),
                e.getEmail(),
                SsnUtils.maskSsn(e.getSsn()),
                e.getEmploymentStartDate(),
                activeVisa
        );
    }

    public static void applyOnboardingRequest(Employee e, OnboardingApplicationRequest r) {
        e.setFirstName(r.firstName());
        e.setLastName(r.lastName());
        e.setMiddleName(r.middleName());
        e.setPreferredName(r.preferredName());
        e.setEmail(r.email());
        e.setCellPhone(r.cellPhone());
        e.setAlternatePhone(r.alternatePhone());
        e.setGender(r.gender());
        e.setSsn(r.ssn());
        e.setDateOfBirth(r.dateOfBirth());
        e.setCitizenshipStatus(r.citizenshipStatus());
        e.setDriverLicense(r.driverLicense());
        e.setDriverLicenseExpiration(r.driverLicenseExpiration());
    }
}
