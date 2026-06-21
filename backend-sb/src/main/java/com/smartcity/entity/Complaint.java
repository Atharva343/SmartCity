package com.smartcity.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.index.GeoSpatialIndexType;
import org.springframework.data.mongodb.core.index.GeoSpatialIndexed;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DocumentReference;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "complaints")
@CompoundIndexes({
    @CompoundIndex(name = "status_createdAt", def = "{'status': 1, 'createdAt': -1}"),
    @CompoundIndex(name = "user_createdAt", def = "{'user': 1, 'createdAt': -1}"),
    @CompoundIndex(name = "priority_status", def = "{'priority': 1, 'status': 1}")
})
public class Complaint {

    @Id
    @JsonProperty("_id")
    private String id;

    private String title;

    private String description;

    private String category;

    @Builder.Default
    private String status = "Pending"; // 'Pending', 'In Progress', 'Resolved', 'Rejected'

    @Builder.Default
    private String priority = "Medium"; // 'Low', 'Medium', 'High', 'Critical'

    @Builder.Default
    private List<ComplaintImage> images = new ArrayList<>();

    private Location location;

    @DocumentReference(lazy = true)
    private User user;

    @DocumentReference(lazy = true)
    private User assignedTo;

    @Builder.Default
    private List<StatusHistoryItem> statusHistory = new ArrayList<>();

    private String adminComment;

    @Builder.Default
    private List<String> upvotes = new ArrayList<>(); // User IDs who upvoted

    @Builder.Default
    private int viewCount = 0;

    private Instant resolvedAt;

    @CreatedDate
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Location {
        @Builder.Default
        private String type = "Point";

        @GeoSpatialIndexed(type = GeoSpatialIndexType.GEO_2DSPHERE)
        private double[] coordinates; // [longitude, latitude]

        private String address;
        private String landmark;

        @Indexed
        private String pincode;

        private String city;
        private String district;
        private String state;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ComplaintImage {
        private String url;
        private String publicId;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class StatusHistoryItem {
        private String status;

        @DocumentReference(lazy = true)
        private User updatedBy;

        private String comment;

        @Builder.Default
        private Instant timestamp = Instant.now();
    }
}
