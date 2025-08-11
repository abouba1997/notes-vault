package com.pmu.learning.dto;

import java.util.UUID;

import com.pmu.learning.model.Role;
import com.pmu.learning.model.VerificationState;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserDTO {
    private UUID id;
    private String name;
    private String email;
    private String phoneNumber;
    private String username;
    private Role role;
    private VerificationState verificationState;
}