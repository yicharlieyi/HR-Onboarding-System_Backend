package bf.backend.employee_service.service;

import bf.backend.employee_service.dto.response.EmployeeSummaryResponse;

import java.util.List;

public interface EmployeeHousingService {

    List<EmployeeSummaryResponse> getMyHouseResidents();
}