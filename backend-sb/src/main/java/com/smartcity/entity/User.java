package com.smartcity.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "users")
public class User {

    @Id
    @JsonProperty("_id")
    private String id;

    private String name;

    @Indexed(unique = true)
    private String email;

    @Indexed(unique = true, partialFilter = "{'phone': {$exists: true, $type: 'string'}}")
    private String phone;

    @JsonIgnore
    private String password;

    @Builder.Default
    private String role = "user"; // 'user' or 'admin'

    private String department; // For admins

    private String employeeId; // For admins

    @Builder.Default
    @JsonProperty("isActive")
    private boolean isActive = true;

    private Instant lastLogin;

    @CreatedDate
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;
}
