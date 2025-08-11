package com.pmu.learning.dto;

import com.pmu.learning.model.Role;

import lombok.Data;

@Data
public class UpdateUserRequest {
    private String name;
    private String email;
    private String phoneNumber;
    private String username;
    private String password;
    private Role role;
}
