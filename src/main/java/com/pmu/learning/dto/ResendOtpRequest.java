package com.pmu.learning.dto;

import com.pmu.learning.model.OtpChannel;

import lombok.Data;

@Data
public class ResendOtpRequest {
    private String identifier; // Can be email, phone or username
    private OtpChannel channel; // EMAIL or PHONE
}
