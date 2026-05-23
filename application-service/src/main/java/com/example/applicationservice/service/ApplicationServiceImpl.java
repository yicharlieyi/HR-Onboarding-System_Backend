package com.example.applicationservice.service;

import com.example.applicationservice.domain.ApplicationWorkFlow;
import com.example.applicationservice.dto.request.ApplicationRequest;
import com.example.applicationservice.dto.request.ApplicationReviewRequest;
import com.example.applicationservice.dto.response.ApplicationResponse;
import com.example.applicationservice.exception.ApplicationNotFoundException;
import com.example.applicationservice.exception.DuplicateApplicationException;
import com.example.applicationservice.exception.InvalidApplicationStatusException;
import com.example.applicationservice.repository.ApplicationWorkFlowRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ApplicationServiceImpl implements ApplicationService {

    private final ApplicationWorkFlowRepository applicationRepository;

    @Override
    @Transactional
    public ApplicationResponse createApplication(ApplicationRequest request) {
        applicationRepository.findByEmployeeIdAndApplicationType(
                        request.getEmployeeId(), request.getApplicationType())
                .ifPresent(app -> {
                    if (!app.getStatus().equals("Completed")) {
                        throw new DuplicateApplicationException(
                                "Employee already has an ongoing " + request.getApplicationType() + " application");
                    }
                });

        ApplicationWorkFlow application = ApplicationWorkFlow.builder()
                .employeeId(request.getEmployeeId())
                .applicationType(request.getApplicationType())
                .status("Open")
                .createDate(LocalDateTime.now())
                .lastModificationDate(LocalDateTime.now())
                .build();

        return toApplicationResponse(applicationRepository.save(application));
    }

    @Override
    public ApplicationResponse getApplicationById(Integer id) {
        ApplicationWorkFlow application = applicationRepository.findById(id)
                .orElseThrow(() -> new ApplicationNotFoundException(
                        "Application not found with id: " + id));
        return toApplicationResponse(application);
    }

    @Override
    public List<ApplicationResponse> getApplicationsByEmployeeId(Integer employeeId) {
        return applicationRepository.findByEmployeeId(employeeId)
                .stream()
                .map(this::toApplicationResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<ApplicationResponse> getAllApplications() {
        return applicationRepository.findAll()
                .stream()
                .map(this::toApplicationResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<ApplicationResponse> getApplicationsByStatus(String status) {
        return applicationRepository.findByStatus(status)
                .stream()
                .map(this::toApplicationResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<ApplicationResponse> getApplicationsByType(String applicationType) {
        return applicationRepository.findByApplicationType(applicationType)
                .stream()
                .map(this::toApplicationResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ApplicationResponse reviewApplication(Integer id, ApplicationReviewRequest request) {
        ApplicationWorkFlow application = applicationRepository.findById(id)
                .orElseThrow(() -> new ApplicationNotFoundException(
                        "Application not found with id: " + id));

        // check if application is Open
        if (!application.getStatus().equals("Open")) {
            throw new InvalidApplicationStatusException(
                    "Application status is " + application.getStatus() + ", only Open applications can be reviewed");
        }

        // check if request status is Completed or Rejected
        if (!request.getStatus().equals("Completed") && !request.getStatus().equals("Rejected")) {
            throw new InvalidApplicationStatusException(
                    "Status must be Completed or Rejected, but got: " + request.getStatus());
        }

        application.setStatus(request.getStatus());
        application.setComment(request.getComment());
        application.setLastModificationDate(LocalDateTime.now());

        return toApplicationResponse(applicationRepository.save(application));
    }

    private ApplicationResponse toApplicationResponse(ApplicationWorkFlow application) {
        return ApplicationResponse.builder()
                .id(application.getId())
                .employeeId(application.getEmployeeId())
                .createDate(application.getCreateDate())
                .lastModificationDate(application.getLastModificationDate())
                .status(application.getStatus())
                .comment(application.getComment())
                .applicationType(application.getApplicationType())
                .documents(List.of())
                .build();
    }
}
