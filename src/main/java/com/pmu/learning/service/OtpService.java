package com.pmu.learning.service;

// import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
// @AllArgsConstructor
public class OtpService {

    @Autowired
    SMSService smsService;

    @Autowired
    EmailService emailService;

    public void sendEmailOtp(String toEmail, String otp) {
        // 🔁 Replace this with your actual email service (e.g. Mailgun, SMTP, etc.)
        log.info("📧 Sending Email OTP to {}: {}", toEmail, otp);
        emailService.sendEmail(toEmail, otp);
    }

    public void sendPhoneOtp(String toPhone, String otp) {
        // 🔁 Replace with your actual SMS gateway (e.g. Twilio, Orange, etc.)
        log.info("📱 Sending SMS OTP to {}: {}", toPhone, otp);
        String message = "Votre code de vérification pour LEARNING est: " + otp;
        smsService.sendSMS(toPhone, message);
    }
}
