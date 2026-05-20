package com.beaconfire.housingservice.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class HouseRequest {

    private String address;

    private Integer maxOccupant;

    private Long landlordId;
}