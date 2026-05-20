package com.beaconfire.housingservice.service;

import com.beaconfire.housingservice.dto.HouseRequest;
import com.beaconfire.housingservice.entity.House;
import com.beaconfire.housingservice.entity.Landlord;
import com.beaconfire.housingservice.repository.HouseRepository;
import com.beaconfire.housingservice.repository.LandlordRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HouseService {

    private final HouseRepository houseRepository;
    private final LandlordRepository landlordRepository;

    public HouseService(HouseRepository houseRepository,
                        LandlordRepository landlordRepository) {
        this.houseRepository = houseRepository;
        this.landlordRepository = landlordRepository;
    }

    public House createHouse(HouseRequest request) {
        House house = new House();
        house.setAddress(request.getAddress());
        house.setMaxOccupant(request.getMaxOccupant());

        if (request.getLandlordId() != null) {
            Landlord landlord = landlordRepository.findById(request.getLandlordId())
                    .orElseThrow(() -> new RuntimeException(
                            "Landlord not found with id: " + request.getLandlordId()
                    ));

            house.setLandlord(landlord);
        }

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