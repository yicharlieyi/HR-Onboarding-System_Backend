package com.example.applicationservice.repository;

import com.example.applicationservice.domain.ApplicationWorkFlow;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ApplicationWorkFlowRepository extends JpaRepository<ApplicationWorkFlow, Integer> {
    // Employee: get all applications by employeeId
    List<ApplicationWorkFlow> findByEmployeeId(Integer employeeId);

    // Employee: get all applications by status
    Optional<ApplicationWorkFlow> findByEmployeeIdAndStatus(Integer employeeId, String status);

    // check if there is an ongoing application
    Optional<ApplicationWorkFlow> findByEmployeeIdAndStatusNot(Integer employeeId, String status);

    // Employee + HR: get application by employeeId and applicationType
    Optional<ApplicationWorkFlow> findByEmployeeIdAndApplicationType(Integer employeeId, String applicationType);

    // HR: get all applications by status
    List<ApplicationWorkFlow> findByStatus(String status);

    // HR: get all applications by applicationType
    List<ApplicationWorkFlow> findByApplicationType(String applicationType);

    // HR: get all applications by applicationType and status
    List<ApplicationWorkFlow> findByApplicationTypeAndStatus(String applicationType, String status);
}
