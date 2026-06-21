package com.smartcity.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ComplaintDto {

    @JsonProperty("_id")
    private String id;

    private String title;
    private String description;
    private String category;
    private String status;
    private String priority;
    private List<ComplaintImageDto> images;
    private LocationDto location;
    private UserDto user;
    private UserDto assignedTo;
    private List<StatusHistoryDto> statusHistory;
    private String adminComment;
    private List<String> upvotes;
    private Integer viewCount;
    private Instant resolvedAt;
    private Instant createdAt;
    private Instant updatedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class LocationDto {
        private String type;
        private double[] coordinates;
        private String address;
        private String landmark;
        private String pincode;
        private String city;
        private String district;
        private String state;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class ComplaintImageDto {
        private String url;
        private String publicId;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class StatusHistoryDto {
        private String status;
        private UserDto updatedBy;
        private String comment;
        private Instant timestamp;
    }
}
