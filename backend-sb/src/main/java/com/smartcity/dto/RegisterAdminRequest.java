package com.smartcity.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegisterAdminRequest {
    private String name;
    private String email;
    private String phone;
    private String password;
    private String department;
    private String employeeId;
    private String inviteCode;
}
