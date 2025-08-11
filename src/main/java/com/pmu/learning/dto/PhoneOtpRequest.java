package com.pmu.learning.dto;

import lombok.Data;

@Data
public class PhoneOtpRequest {
    private String phoneNumber;
    private String otp;
}
