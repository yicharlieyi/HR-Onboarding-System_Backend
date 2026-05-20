package com.beaconfire.housingservice.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LandlordRequest {

    private String firstName;

    private String lastName;

    private String email;

    private String cellPhone;
}