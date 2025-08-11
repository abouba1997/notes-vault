package com.pmu.learning.dto;

import lombok.Data;

@Data
public class EmailOtpRequest {
    private String email;
    private String otp;
}
