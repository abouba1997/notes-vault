package com.pmu.learning.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RegisterResponse {
    private String message;
    private String emailOtp;
    private String phoneOtp;
}
