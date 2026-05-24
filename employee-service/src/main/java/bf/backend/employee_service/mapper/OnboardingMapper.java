package bf.backend.employee_service.mapper;

import bf.backend.employee_service.dto.response.OnboardingApplicationResponse;
import bf.backend.employee_service.entity.ApplicationStatus;
import bf.backend.employee_service.entity.Employee;
import bf.backend.employee_service.entity.OnboardingApplication;

public final class OnboardingMapper {

    private OnboardingMapper() {}

    public static OnboardingApplicationResponse toResponse(OnboardingApplication app) {
        return new OnboardingApplicationResponse(
                app.getId(),
                app.getEmployee() != null ? app.getEmployee().getId() : null,
                app.getStatus(),
                app.getHrFeedback(),
                app.getSubmittedAt(),
                app.getReviewedAt(),
                app.getReviewedBy(),
                app.getCreatedAt(),
                app.getUpdatedAt()
        );
    }

    public static OnboardingApplication newApplication(Employee employee) {
        OnboardingApplication app = new OnboardingApplication();
        app.setEmployee(employee);
        app.setStatus(ApplicationStatus.NOT_STARTED);
        return app;
    }
}
