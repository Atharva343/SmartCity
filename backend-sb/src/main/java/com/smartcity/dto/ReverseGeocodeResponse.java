package com.smartcity.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReverseGeocodeResponse {
    private boolean success;
    private String display;
    private Components components;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Components {
        private String road;
        private String suburb;
        private String city;
        private String district;
        private String state;
        private String pincode;
        private String landmark;
        private String country;
    }
}
