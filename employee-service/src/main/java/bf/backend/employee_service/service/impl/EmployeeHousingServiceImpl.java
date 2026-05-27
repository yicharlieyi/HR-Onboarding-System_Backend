package bf.backend.employee_service.service.impl;

import bf.backend.employee_service.dto.response.EmployeeSummaryResponse;
import bf.backend.employee_service.entity.Employee;
import bf.backend.employee_service.entity.VisaStatus;
import bf.backend.employee_service.exception.ResourceNotFoundException;
import bf.backend.employee_service.mapper.EmployeeMapper;
import bf.backend.employee_service.repository.EmployeeRepository;
import bf.backend.employee_service.repository.VisaStatusRepository;
import bf.backend.employee_service.service.EmployeeHousingService;
import bf.backend.employee_service.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeeHousingServiceImpl implements EmployeeHousingService {

    private final EmployeeRepository employeeRepository;
    private final VisaStatusRepository visaStatusRepository;

    @Override
    public List<EmployeeSummaryResponse> getMyHouseResidents() {
        Long currentUserId = SecurityUtils.getCurrentUserId();

        Employee currentEmployee = employeeRepository.findByUserId(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee profile not found"));

        Long houseId = currentEmployee.getHouseId();

        if (houseId == null) {
            return List.of();
        }

        return employeeRepository.findByHouseId(houseId)
                .stream()
                .map(e -> {
                    VisaStatus activeVisa = visaStatusRepository
                            .findByEmployeeIdAndActiveFlagTrue(e.getId())
                            .orElse(null);
                    return EmployeeMapper.toSummary(e, activeVisa);
                })
                .toList();
    }
}