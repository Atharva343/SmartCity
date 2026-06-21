package com.smartcity.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserDto {

    @JsonProperty("_id")
    private String id;

    private String name;
    private String email;
    private String phone;
    private String role;
    private String department;
    private String employeeId;

    @JsonProperty("isActive")
    private Boolean isActive;

    private Instant lastLogin;
    private Instant createdAt;
    private Instant updatedAt;
}
