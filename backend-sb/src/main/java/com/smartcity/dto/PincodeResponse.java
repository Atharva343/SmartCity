package com.smartcity.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PincodeResponse {
    private boolean success;
    private double lat;
    private double lng;
    private String display;
    private String city;
    private String district;
    private String state;
}
