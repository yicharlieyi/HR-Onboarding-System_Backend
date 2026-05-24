package bf.backend.employee_service.service.impl;

import bf.backend.employee_service.dto.response.ApplicationTrackingItem;
import bf.backend.employee_service.dto.response.EmployeeSummaryResponse;
import bf.backend.employee_service.dto.response.PageResponse;
import bf.backend.employee_service.entity.ApplicationStatus;
import bf.backend.employee_service.entity.DocumentType;
import bf.backend.employee_service.entity.Employee;
import bf.backend.employee_service.entity.VisaStatus;
import bf.backend.employee_service.entity.VisaType;
import bf.backend.employee_service.mapper.EmployeeMapper;
import bf.backend.employee_service.repository.EmployeeRepository;
import bf.backend.employee_service.repository.OnboardingApplicationRepository;
import bf.backend.employee_service.repository.VisaStatusRepository;
import bf.backend.employee_service.service.HrEmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class HrEmployeeServiceImpl implements HrEmployeeService {

    private static final int PAGE_SIZE = 10;
    private static final String STEM_OPT_APP_TYPE = "VISA_STEM_OPT";

    private final EmployeeRepository employeeRepository;
    private final OnboardingApplicationRepository onboardingApplicationRepository;
    private final VisaStatusRepository visaStatusRepository;

    @Override
    public PageResponse<EmployeeSummaryResponse> listEmployees(int page) {
        Pageable pageable = PageRequest.of(page, PAGE_SIZE, Sort.by("id").ascending());
        return PageResponse.of(employeeRepository.findAll(pageable).map(EmployeeMapper::toSummary));
    }

    @Override
    public List<EmployeeSummaryResponse> searchEmployees(String query) {
        return employeeRepository.searchByName(query, Pageable.unpaged())
                .stream()
                .map(EmployeeMapper::toSummary)
                .toList();
    }

    @Override
    public List<ApplicationTrackingItem> getApplicationTrackingItems() {
        List<ApplicationTrackingItem> items = new ArrayList<>();

        onboardingApplicationRepository.findByStatus(ApplicationStatus.PENDING)
                .forEach(app -> {
                    Employee emp = app.getEmployee();
                    items.add(new ApplicationTrackingItem(
                            app.getId(),
                            emp.getId(),
                            emp.getFirstName() + " " + emp.getLastName(),
                            "ONBOARDING",
                            "PENDING",
                            app.getUpdatedAt()
                    ));
                });

        visaStatusRepository
                .findPendingStemOptReviews(VisaType.F1_OPT_STEM, STEM_OPT_APP_TYPE, DocumentType.OPT_EAD)
                .forEach(vs -> {
                    Employee emp = vs.getEmployee();
                    items.add(new ApplicationTrackingItem(
                            vs.getId(),
                            emp.getId(),
                            emp.getFirstName() + " " + emp.getLastName(),
                            "STEM_OPT_REVIEW",
                            "AWAITING_REVIEW",
                            vs.getLastModificationDate()
                    ));
                });

        return items;
    }
}
