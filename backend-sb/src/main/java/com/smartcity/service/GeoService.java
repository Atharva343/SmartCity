package com.smartcity.service;

import com.smartcity.dto.PincodeResponse;
import com.smartcity.dto.ReverseGeocodeResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
public class GeoService {

    private static final String NOMINATIM_UA = "SmartCityPortal/3.0 (civic@smartcity.gov.in)";

    @Autowired
    private RestClient restClient;

    public ReverseGeocodeResponse reverseGeocode(double lat, double lng) {
        String url = String.format("https://nominatim.openstreetmap.org/reverse?format=jsonv2&lat=%f&lon=%f&addressdetails=1&zoom=18", lat, lng);
        try {
            Map<String, Object> response = restClient.get()
                    .uri(url)
                    .header("User-Agent", NOMINATIM_UA)
                    .retrieve()
                    .body(new ParameterizedTypeReference<Map<String, Object>>() {});

            if (response == null || response.containsKey("error")) {
                String errorMsg = response != null ? String.valueOf(response.get("error")) : "Unknown Nominatim error";
                throw new RuntimeException(errorMsg);
            }

            Map<String, Object> address = (Map<String, Object>) response.getOrDefault("address", Collections.emptyMap());

            String road = getFirstNonEmpty(address, "road", "pedestrian", "footway", "path");
            String suburb = getFirstNonEmpty(address, "suburb", "neighbourhood", "quarter");
            String city = getFirstNonEmpty(address, "city", "town", "village", "county");
            String district = getFirstNonEmpty(address, "state_district", "county");
            String state = getFirstNonEmpty(address, "state");
            String pincode = getFirstNonEmpty(address, "postcode");
            String landmark = getFirstNonEmpty(address, "amenity", "shop", "tourism", "leisure", "historic");
            String country = getFirstNonEmpty(address, "country");

            ReverseGeocodeResponse.Components comp = ReverseGeocodeResponse.Components.builder()
                    .road(road)
                    .suburb(suburb)
                    .city(city)
                    .district(district)
                    .state(state)
                    .pincode(pincode)
                    .landmark(landmark)
                    .country(country)
                    .build();

            return ReverseGeocodeResponse.builder()
                    .success(true)
                    .display(String.valueOf(response.get("display_name")))
                    .components(comp)
                    .build();

        } catch (Exception e) {
            throw new RuntimeException("Geocoding service unavailable. Please fill address manually.", e);
        }
    }

    public PincodeResponse pincodeLookup(String code) {
        String url = String.format("https://nominatim.openstreetmap.org/search?postalcode=%s&country=India&format=jsonv2&addressdetails=1&limit=1", code);
        try {
            List<Map<String, Object>> response = restClient.get()
                    .uri(url)
                    .header("User-Agent", NOMINATIM_UA)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<Map<String, Object>>>() {});

            if (response == null || response.isEmpty()) {
                throw new IllegalArgumentException("Pincode " + code + " not found. Please verify and try again.");
            }

            Map<String, Object> result = response.get(0);
            Map<String, Object> address = (Map<String, Object>) result.getOrDefault("address", Collections.emptyMap());

            double lat = Double.parseDouble(String.valueOf(result.get("lat")));
            double lng = Double.parseDouble(String.valueOf(result.get("lon")));
            String display = String.valueOf(result.get("display_name"));

            String city = getFirstNonEmpty(address, "city", "town", "village");
            String district = getFirstNonEmpty(address, "state_district", "county");
            String state = getFirstNonEmpty(address, "state");

            return PincodeResponse.builder()
                    .success(true)
                    .lat(lat)
                    .lng(lng)
                    .display(display)
                    .city(city)
                    .district(district)
                    .state(state)
                    .build();

        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Pincode lookup service unavailable. Please enter location manually.", e);
        }
    }

    private String getFirstNonEmpty(Map<String, Object> map, String... keys) {
        for (String key : keys) {
            Object val = map.get(key);
            if (val != null && !String.valueOf(val).trim().isEmpty()) {
                return String.valueOf(val).trim();
            }
        }
        return "";
    }
}
