package bf.backend.employee_service.service.impl;

import bf.backend.employee_service.dto.response.ApplicationTrackingItem;
import bf.backend.employee_service.dto.response.EmployeeSummaryResponse;
import bf.backend.employee_service.dto.response.PageResponse;
import bf.backend.employee_service.entity.*;
import bf.backend.employee_service.mapper.EmployeeMapper;
import bf.backend.employee_service.repository.EmployeeRepository;
import bf.backend.employee_service.repository.OnboardingApplicationRepository;
import bf.backend.employee_service.repository.PersonalDocumentRepository;
import bf.backend.employee_service.repository.VisaStatusRepository;
import bf.backend.employee_service.service.HrEmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class HrEmployeeServiceImpl implements HrEmployeeService {

    private static final int PAGE_SIZE = 10;
    private static final String STEM_OPT_APP_TYPE = "VISA_STEM_OPT";

    private final EmployeeRepository employeeRepository;
    private final OnboardingApplicationRepository onboardingApplicationRepository;
    private final VisaStatusRepository visaStatusRepository;
    private final PersonalDocumentRepository personalDocumentRepository;

    @Override
    public PageResponse<EmployeeSummaryResponse> listEmployees(int page) {
        Pageable pageable = PageRequest.of(page, PAGE_SIZE, Sort.by("id").ascending());
        Page<EmployeeSummaryResponse> summaries = employeeRepository.findAll(pageable).map(e -> {
            VisaStatus activeVisa = visaStatusRepository
                    .findByEmployeeIdAndActiveFlagTrue(e.getId()).orElse(null);
            return EmployeeMapper.toSummary(e, activeVisa);
        });
        return PageResponse.of(summaries);
    }

    @Override
    public List<EmployeeSummaryResponse> searchEmployees(String query) {
        return employeeRepository.searchByName(query)
                .stream()
                .map(e -> {
                    VisaStatus activeVisa = visaStatusRepository
                            .findByEmployeeIdAndActiveFlagTrue(e.getId()).orElse(null);
                    return EmployeeMapper.toSummary(e, activeVisa);
                })
                .toList();
    }

    @Override
    public List<EmployeeSummaryResponse> getResidentsByHouseId(Long houseId) {
        return employeeRepository.findByHouseId(houseId)
                .stream()
                .map(e -> {
                    VisaStatus activeVisa = visaStatusRepository
                            .findByEmployeeIdAndActiveFlagTrue(e.getId()).orElse(null);
                    return EmployeeMapper.toSummary(e, activeVisa);
                })
                .toList();
    }

    @Override
    public List<ApplicationTrackingItem> getApplicationTrackingItems() {
        List<ApplicationTrackingItem> items = new ArrayList<>();

        onboardingApplicationRepository.findByStatus(ApplicationStatus.PENDING)
                .forEach(app -> {
                    Employee emp = employeeRepository.findById(app.getEmployeeId()).orElse(null);
                    if (emp == null) return;
                    items.add(new ApplicationTrackingItem(
                            app.getId(),
                            emp.getId(),
                            emp.getFirstName() + " " + emp.getLastName(),
                            "ONBOARDING",
                            "PENDING",
                            app.getUpdatedAt()
                    ));
                });

        List<VisaStatus> stemOptVisas = visaStatusRepository
                .findByVisaTypeAndActiveFlagTrue(VisaType.F1_OPT_STEM);
        stemOptVisas.stream()
                .filter(vs -> personalDocumentRepository.existsByEmployeeIdAndApplicationTypeAndDocumentType(
                        vs.getEmployeeId(), STEM_OPT_APP_TYPE, DocumentType.OPT_EAD))
                .forEach(vs -> {
                    Employee emp = employeeRepository.findById(vs.getEmployeeId()).orElse(null);
                    if (emp == null) return;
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
