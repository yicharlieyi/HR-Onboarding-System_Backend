package com.beaconfire.housingservice.client;

import com.beaconfire.housingservice.dto.EmployeeProfileDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "employee-service")
public interface EmployeeServiceClient {

    @GetMapping("/employee/profile/{userId}")
    EmployeeProfileDTO getEmployeeProfile(@PathVariable("userId") Long userId);
}
