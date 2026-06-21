package com.smartcity.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HeatmapPointDto {
    private double lat;
    private double lng;
    private String category;
    private String status;
    private String priority;
    private double intensity;
}
