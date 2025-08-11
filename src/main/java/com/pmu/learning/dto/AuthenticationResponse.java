package com.pmu.learning.dto;

import com.pmu.learning.model.VerificationState;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@AllArgsConstructor
@Builder
public class AuthenticationResponse {
    private String token;
    private UserDTO user;
    private VerificationState verificationState;
    private String pendingEmail;
    private String pendingPhone;
}