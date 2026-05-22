package com.beaconfire.housingservice.controller;

import com.beaconfire.housingservice.dto.FacilityRequest;
import com.beaconfire.housingservice.dto.FacilityResponse;
import com.beaconfire.housingservice.service.FacilityService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/housing/facilities")
public class FacilityController {

    private final FacilityService facilityService;

    public FacilityController(FacilityService facilityService) {
        this.facilityService = facilityService;
    }

    @PostMapping
    public FacilityResponse createFacility(@Valid @RequestBody FacilityRequest request) {
        return facilityService.createFacility(request);
    }

    @GetMapping
    public List<FacilityResponse> getAllFacilities() {
        return facilityService.getAllFacilities();
    }

    @GetMapping("/{id}")
    public FacilityResponse getFacilityById(@PathVariable Long id) {
        return facilityService.getFacilityById(id);
    }

    @GetMapping("/house/{houseId}")
    public List<FacilityResponse> getFacilitiesByHouseId(@PathVariable Long houseId) {
        return facilityService.getFacilitiesByHouseId(houseId);
    }

    @PutMapping("/{id}")
    public FacilityResponse updateFacility(@PathVariable Long id,
                                           @Valid @RequestBody FacilityRequest request) {
        return facilityService.updateFacility(id, request);
    }

    @DeleteMapping("/{id}")
    public String deleteFacility(@PathVariable Long id) {
        facilityService.deleteFacility(id);
        return "Facility deleted successfully";
    }
}