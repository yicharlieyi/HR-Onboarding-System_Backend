package bf.backend.employee_service.service.impl;

import bf.backend.employee_service.dto.request.*;
import bf.backend.employee_service.dto.response.EmployeeFullProfileResponse;
import bf.backend.employee_service.dto.response.EmployeeProfileResponse;
import bf.backend.employee_service.entity.Address;
import bf.backend.employee_service.entity.Contact;
import bf.backend.employee_service.entity.Employee;
import bf.backend.employee_service.exception.ResourceNotFoundException;
import bf.backend.employee_service.exception.UnauthorizedActionException;
import bf.backend.employee_service.mapper.EmployeeMapper;
import bf.backend.employee_service.repository.EmployeeRepository;
import bf.backend.employee_service.service.EmployeeProfileService;
import bf.backend.employee_service.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EmployeeProfileServiceImpl implements EmployeeProfileService {

    private final EmployeeRepository employeeRepository;

    @Override
    public EmployeeProfileResponse getMyProfile() {
        Long userId = SecurityUtils.getCurrentUserId();
        Employee employee = employeeRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee profile not found for current user"));
        return EmployeeMapper.toProfileResponse(employee);
    }

    @Override
    public EmployeeProfileResponse getProfileById(Long employeeId) {
        Employee employee = findById(employeeId);
        checkAccess(employee);
        return EmployeeMapper.toProfileResponse(employee);
    }

    @Override
    public EmployeeFullProfileResponse getFullProfileById(Long employeeId) {
        return EmployeeMapper.toFullProfileResponse(findById(employeeId));
    }

    @Override
    @Transactional
    public EmployeeProfileResponse updateName(Long employeeId, UpdateNameRequest req) {
        Employee employee = findById(employeeId);
        checkAccess(employee);
        employee.setFirstName(req.firstName());
        employee.setLastName(req.lastName());
        employee.setMiddleName(req.middleName());
        employee.setPreferredName(req.preferredName());
        return EmployeeMapper.toProfileResponse(employeeRepository.save(employee));
    }

    @Override
    @Transactional
    public EmployeeProfileResponse updateAddress(Long employeeId, UpdateAddressRequest req) {
        Employee employee = findById(employeeId);
        checkAccess(employee);

        Address address = employee.getAddresses().stream()
                .filter(a -> a.getType() == req.type())
                .findFirst()
                .orElseGet(() -> {
                    Address a = new Address();
                    employee.addAddress(a);
                    return a;
                });

        address.setType(req.type());
        address.setAddressLine1(req.addressLine1());
        address.setAddressLine2(req.addressLine2());
        address.setCity(req.city());
        address.setState(req.state());
        address.setZipCode(req.zipCode());

        return EmployeeMapper.toProfileResponse(employeeRepository.save(employee));
    }

    @Override
    @Transactional
    public EmployeeProfileResponse updateContact(Long employeeId, UpdateContactRequest req) {
        Employee employee = findById(employeeId);
        checkAccess(employee);

        // For REFERENCE: find the single existing one or create it.
        // For EMERGENCY: update the first existing one, or create a new one.
        Contact contact = employee.getContacts().stream()
                .filter(c -> c.getType() == req.type())
                .findFirst()
                .orElseGet(() -> {
                    Contact c = new Contact();
                    employee.addContact(c);
                    return c;
                });

        contact.setType(req.type());
        contact.setFirstName(req.firstName());
        contact.setLastName(req.lastName());
        contact.setMiddleName(req.middleName());
        contact.setCellPhone(req.cellPhone());
        contact.setAlternatePhone(req.alternatePhone());
        contact.setEmail(req.email());
        contact.setRelationship(req.relationship());
        contact.setAddress(req.address());

        return EmployeeMapper.toProfileResponse(employeeRepository.save(employee));
    }

    @Override
    @Transactional
    public EmployeeProfileResponse updateEmployment(Long employeeId, UpdateEmploymentRequest req) {
        Employee employee = findById(employeeId);
        checkAccess(employee);
        employee.setEmploymentStartDate(req.employmentStartDate());
        employee.setEmploymentEndDate(req.employmentEndDate());
        employee.setDriverLicense(req.driverLicense());
        employee.setDriverLicenseExpiration(req.driverLicenseExpiration());
        employee.setHouseId(req.houseId());
        return EmployeeMapper.toProfileResponse(employeeRepository.save(employee));
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    private Employee findById(Long employeeId) {
        return employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee not found: " + employeeId));
    }

    private void checkAccess(Employee employee) {
        if (!SecurityUtils.isHr()
                && !employee.getUserId().equals(SecurityUtils.getCurrentUserId())) {
            throw new UnauthorizedActionException(
                    "Access denied to employee profile " + employee.getId());
        }
    }
}
