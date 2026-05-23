package bf.backend.employee_service.service;

import bf.backend.employee_service.dto.request.*;
import bf.backend.employee_service.dto.response.EmployeeFullProfileResponse;
import bf.backend.employee_service.dto.response.EmployeeProfileResponse;

public interface EmployeeProfileService {

    EmployeeProfileResponse getMyProfile();

    EmployeeProfileResponse getProfileById(Long employeeId);

    EmployeeFullProfileResponse getFullProfileById(Long employeeId);

    EmployeeProfileResponse updateName(Long employeeId, UpdateNameRequest req);

    EmployeeProfileResponse updateAddress(Long employeeId, UpdateAddressRequest req);

    EmployeeProfileResponse updateContact(Long employeeId, UpdateContactRequest req);

    EmployeeProfileResponse updateEmployment(Long employeeId, UpdateEmploymentRequest req);
}
