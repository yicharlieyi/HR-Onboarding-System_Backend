package com.beaconfire.housingservice.service;

import com.beaconfire.housingservice.dto.HouseRequest;
import com.beaconfire.housingservice.dto.HouseResponse;
import com.beaconfire.housingservice.entity.House;
import com.beaconfire.housingservice.entity.Landlord;
import com.beaconfire.housingservice.exception.ResourceNotFoundException;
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

    public HouseResponse  createHouse(HouseRequest request) {
        House house = new House();
        house.setAddress(request.getAddress());
        house.setMaxOccupant(request.getMaxOccupant());

        if (request.getLandlordId() != null) {
            Landlord landlord = landlordRepository.findById(request.getLandlordId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Landlord not found with id: " + request.getLandlordId()
                    ));

            house.setLandlord(landlord);
        }

        House savedHouse = houseRepository.save(house);
        return mapToHouseResponse(savedHouse);
    }

    public List<HouseResponse> getAllHouses() {
        return houseRepository.findAll()
                .stream()
                .map(this::mapToHouseResponse)
                .toList();
    }

    public HouseResponse getHouseById(Long id) {
        House house = houseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("House not found with id: " + id));

        return mapToHouseResponse(house);
    }

    public HouseResponse updateHouse(Long id, HouseRequest request) {
        House house = houseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("House not found with id: " + id));

        Landlord landlord = landlordRepository.findById(request.getLandlordId())
                .orElseThrow(() -> new ResourceNotFoundException("Landlord not found with id: " + request.getLandlordId()));

        house.setAddress(request.getAddress());
        house.setMaxOccupant(request.getMaxOccupant());
        house.setLandlord(landlord);

        House updatedHouse = houseRepository.save(house);
        return mapToHouseResponse(updatedHouse);
    }

    public void deleteHouse(Long id) {
        if (!houseRepository.existsById(id)) {
            throw new ResourceNotFoundException("House not found with id: " + id);
        }

        houseRepository.deleteById(id);
    }

    private HouseResponse mapToHouseResponse(House house) {
        String landlordName = null;
        Long landlordId = null;
        String landlordEmail = null;
        String landlordPhone = null;

        if (house.getLandlord() != null) {
            landlordId = house.getLandlord().getId();
            landlordName = house.getLandlord().getFirstName() + " " + house.getLandlord().getLastName();
            landlordEmail = house.getLandlord().getEmail();
            landlordPhone = house.getLandlord().getCellPhone();
        }

        return HouseResponse.builder()
                .id(house.getId())
                .address(house.getAddress())
                .maxOccupant(house.getMaxOccupant())
                .landlordId(landlordId)
                .landlordName(landlordName)
                .landlordEmail(landlordEmail)
                .landlordPhone(landlordPhone)
                .createDate(house.getCreateDate())
                .lastModificationDate(house.getLastModificationDate())
                .build();
    }
}