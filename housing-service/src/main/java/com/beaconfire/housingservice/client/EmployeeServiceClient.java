package com.beaconfire.housingservice.client;

import com.beaconfire.housingservice.config.FeignConfig;
import com.beaconfire.housingservice.dto.EmployeeNameResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(
        name = "employee-service",
        configuration = FeignConfig.class
)
public interface EmployeeServiceClient {

    @GetMapping("/employee/users/{userId}/name")
    EmployeeNameResponse getEmployeeNameByUserId(@PathVariable("userId") Long userId);
}