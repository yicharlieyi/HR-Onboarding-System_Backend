package com.beaconfire.housingservice.service;

import com.beaconfire.housingservice.entity.Landlord;
import com.beaconfire.housingservice.repository.LandlordRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LandlordService {

    private final LandlordRepository landlordRepository;

    public LandlordService(LandlordRepository landlordRepository) {
        this.landlordRepository = landlordRepository;
    }

    public Landlord createLandlord(Landlord landlord) {
        return landlordRepository.save(landlord);
    }

    public List<Landlord> getAllLandlords() {
        return landlordRepository.findAll();
    }

    public Landlord getLandlordById(Long id) {
        return landlordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Landlord not found with id: " + id));
    }

    public Landlord updateLandlord(Long id, Landlord request) {
        Landlord landlord = landlordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Landlord not found with id: " + id));

        landlord.setFirstName(request.getFirstName());
        landlord.setLastName(request.getLastName());
        landlord.setEmail(request.getEmail());
        landlord.setCellPhone(request.getCellPhone());

        return landlordRepository.save(landlord);
    }

    public void deleteLandlord(Long id) {
        if (!landlordRepository.existsById(id)) {
            throw new RuntimeException("Landlord not found with id: " + id);
        }

        landlordRepository.deleteById(id);
    }
}