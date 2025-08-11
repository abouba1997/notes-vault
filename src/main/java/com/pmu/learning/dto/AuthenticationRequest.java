package com.pmu.learning.dto;

import lombok.Data;

@Data
public class AuthenticationRequest {
    private String identifier; // Can be email, phone or username
    private String password;
}
