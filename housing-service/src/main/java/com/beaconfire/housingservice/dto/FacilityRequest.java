package com.beaconfire.housingservice.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FacilityRequest {

    private Long houseId;

    private String type;

    private String description;

    private Integer quantity;
}