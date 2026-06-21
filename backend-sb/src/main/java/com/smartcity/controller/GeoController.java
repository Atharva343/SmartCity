package com.smartcity.controller;

import com.smartcity.dto.PincodeResponse;
import com.smartcity.dto.ReverseGeocodeResponse;
import com.smartcity.exception.ApiException;
import com.smartcity.service.GeoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/geo")
public class GeoController {

    @Autowired
    private GeoService geoService;

    @GetMapping("/reverse")
    public ResponseEntity<ReverseGeocodeResponse> reverseGeocode(
            @RequestParam(value = "lat", required = false) Double lat,
            @RequestParam(value = "lng", required = false) Double lng) {

        if (lat == null || lng == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "lat and lng required");
        }

        ReverseGeocodeResponse response = geoService.reverseGeocode(lat, lng);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/pincode")
    public ResponseEntity<PincodeResponse> pincodeLookup(
            @RequestParam(value = "code", required = false) String code) {

        if (code == null || code.trim().isEmpty() || !code.trim().matches("^\\d{6}$")) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Please provide a valid 6-digit Indian pincode");
        }

        PincodeResponse response = geoService.pincodeLookup(code.trim());
        return ResponseEntity.ok(response);
    }
}
