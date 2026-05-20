package com.beaconfire.housingservice.service;

import com.beaconfire.housingservice.entity.House;
import com.beaconfire.housingservice.repository.HouseRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HouseService {

    private final HouseRepository houseRepository;

    public HouseService(HouseRepository houseRepository) {
        this.houseRepository = houseRepository;
    }

    public House createHouse(House house) {
        return houseRepository.save(house);
    }

    public List<House> getAllHouses() {
        return houseRepository.findAll();
    }

    public House getHouseById(Long id) {
        return houseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("House not found with id: " + id));
    }

    public void deleteHouse(Long id) {
        if (!houseRepository.existsById(id)) {
            throw new RuntimeException("House not found with id: " + id);
        }
        houseRepository.deleteById(id);
    }
}