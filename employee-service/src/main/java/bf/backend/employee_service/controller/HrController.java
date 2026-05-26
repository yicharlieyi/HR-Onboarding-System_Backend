package bf.backend.employee_service.controller;

import bf.backend.employee_service.dto.response.ApplicationTrackingItem;
import bf.backend.employee_service.dto.response.EmployeeSummaryResponse;
import bf.backend.employee_service.dto.response.PageResponse;
import bf.backend.employee_service.service.HrEmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/employee/hr")
@RequiredArgsConstructor
@PreAuthorize("hasRole('HR')")
@Tag(name = "HR", description = "HR-only endpoints — employee roster, search, and application tracking")
@SecurityRequirement(name = "BearerAuth")
public class HrController {

    private final HrEmployeeService hrEmployeeService;

    @GetMapping("/employees")
    @Operation(summary = "Paginated employee list ordered by ID (10 per page)")
    @ApiResponse(responseCode = "200", description = "Page of employee summaries returned")
    @ApiResponse(responseCode = "403", description = "HR role required")
    public ResponseEntity<PageResponse<EmployeeSummaryResponse>> listEmployees(
            @RequestParam(defaultValue = "0") int page) {
        return ResponseEntity.ok(hrEmployeeService.listEmployees(page));
    }

    @GetMapping("/employees/search")
    @Operation(summary = "Search employees by first name, last name, or preferred name (case-insensitive)")
    @ApiResponse(responseCode = "200", description = "Matching employee summaries returned")
    @ApiResponse(responseCode = "403", description = "HR role required")
    public ResponseEntity<List<EmployeeSummaryResponse>> searchEmployees(
            @RequestParam("q") String query) {
        return ResponseEntity.ok(hrEmployeeService.searchEmployees(query));
    }

    @GetMapping("/house/{houseId}/residents")
    @Operation(summary = "Get all employees assigned to a house — HR only")
    @ApiResponse(responseCode = "200", description = "Resident list returned")
    @ApiResponse(responseCode = "403", description = "HR role required")
    public ResponseEntity<List<EmployeeSummaryResponse>> getResidentsByHouseId(
            @PathVariable Long houseId) {
        return ResponseEntity.ok(hrEmployeeService.getResidentsByHouseId(houseId));
    }

    @GetMapping("/tracking")
    @Operation(summary = "Combined application tracking — PENDING onboarding and STEM OPT EAD uploads awaiting review")
    @ApiResponse(responseCode = "200", description = "Tracking items returned")
    @ApiResponse(responseCode = "403", description = "HR role required")
    public ResponseEntity<List<ApplicationTrackingItem>> getApplicationTrackingItems() {
        return ResponseEntity.ok(hrEmployeeService.getApplicationTrackingItems());
    }
}
