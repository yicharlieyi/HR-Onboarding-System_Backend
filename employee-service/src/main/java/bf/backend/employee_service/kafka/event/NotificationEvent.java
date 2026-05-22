package bf.backend.employee_service.kafka.event;

import bf.backend.employee_service.entity.ApplicationStatus;

import java.time.LocalDateTime;

public record NotificationEvent(
        String eventType,
        Long employeeId,
        Long userId,
        Long applicationId,
        ApplicationStatus status,
        String hrFeedback,
        LocalDateTime reviewedAt
) {}
