package com.beaconfire.housingservice.controller;

import com.beaconfire.housingservice.entity.Landlord;
import com.beaconfire.housingservice.service.LandlordService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/housing/landlords")
public class LandlordController {

    private final LandlordService landlordService;

    public LandlordController(LandlordService landlordService) {
        this.landlordService = landlordService;
    }

    @PostMapping
    public Landlord createLandlord(@RequestBody Landlord landlord) {
        return landlordService.createLandlord(landlord);
    }

    @GetMapping
    public List<Landlord> getAllLandlords() {
        return landlordService.getAllLandlords();
    }

    @GetMapping("/{id}")
    public Landlord getLandlordById(@PathVariable Long id) {
        return landlordService.getLandlordById(id);
    }

    @PutMapping("/{id}")
    public Landlord updateLandlord(@PathVariable Long id, @RequestBody Landlord landlord) {
        return landlordService.updateLandlord(id, landlord);
    }

    @DeleteMapping("/{id}")
    public String deleteLandlord(@PathVariable Long id) {
        landlordService.deleteLandlord(id);
        return "Landlord deleted successfully";
    }
}