package com.beaconfire.housingservice.controller;

import com.beaconfire.housingservice.dto.HouseRequest;
import com.beaconfire.housingservice.dto.HouseResponse;
import com.beaconfire.housingservice.entity.House;
import com.beaconfire.housingservice.service.HouseService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/housing/houses")
public class HouseController {

    private final HouseService houseService;

    public HouseController(HouseService houseService) {
        this.houseService = houseService;
    }

    @PostMapping
    public HouseResponse createHouse(@Valid @RequestBody HouseRequest request) {
        return houseService.createHouse(request);
    }

    @GetMapping
    public List<HouseResponse> getAllHouses() {
        return houseService.getAllHouses();
    }

    @GetMapping("/{id}")
    public HouseResponse getHouseById(@PathVariable Long id) {
        return houseService.getHouseById(id);
    }

    @PutMapping("/{id}")
    public HouseResponse updateHouse(@PathVariable Long id,
                                     @Valid @RequestBody HouseRequest request) {
        return houseService.updateHouse(id, request);
    }

    @DeleteMapping("/{id}")
    public String deleteHouse(@PathVariable Long id) {
        houseService.deleteHouse(id);
        return "House deleted successfully";
    }
}