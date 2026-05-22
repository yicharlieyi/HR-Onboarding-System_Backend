package bf.backend.employee_service.kafka.event;

import bf.backend.employee_service.entity.StemOptStep;

import java.time.LocalDateTime;

public record VisaWorkflowEvent(
        String eventType,
        Long employeeId,
        Long userId,
        Long visaStatusId,
        StemOptStep step,
        LocalDateTime occurredAt
) {}
