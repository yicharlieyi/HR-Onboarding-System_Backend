package bf.backend.employee_service.dto.response;

import bf.backend.employee_service.entity.ApplicationStatus;

import java.time.LocalDateTime;

public record OnboardingApplicationResponse(
        Long id,
        Long employeeId,
        ApplicationStatus status,
        String hrFeedback,
        LocalDateTime submittedAt,
        LocalDateTime reviewedAt,
        Long reviewedBy,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
