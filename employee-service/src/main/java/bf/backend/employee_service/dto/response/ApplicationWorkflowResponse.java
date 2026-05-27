package bf.backend.employee_service.dto.response;

import java.time.LocalDateTime;

public record ApplicationWorkflowResponse(
        Integer id,
        Long employeeId,
        LocalDateTime createDate,
        LocalDateTime lastModificationDate,
        String status,
        String currentStep,
        String comment,
        String applicationType
) {}
