package com.pmu.learning.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class EmailService {
    private JavaMailSender javaMailSender;

    @Value("${spring.mail.username:}")
    private String emailFrom;

    public EmailService(JavaMailSender _javaMailSender) {
        this.javaMailSender = _javaMailSender;
    }

    @Async
    public void sendEmail(String email, String otp) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();

            message.setFrom(emailFrom);
            message.setTo(email);
            message.setSubject("Code OTP pour la vérification de votre email");
            message.setText("Votre code de vérification est: " + otp);

            javaMailSender.send(message);
            log.info("Email envoyé avec succès.");
        } catch (Exception e) {
            log.info("Erreur lors de l'envoi de l'email: " + e.getMessage());
        }
    }
}
