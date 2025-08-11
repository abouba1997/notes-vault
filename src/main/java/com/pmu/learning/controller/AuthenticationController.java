package com.pmu.learning.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pmu.learning.dto.ApiResponse;
import com.pmu.learning.dto.AuthenticationRequest;
import com.pmu.learning.dto.AuthenticationResponse;
import com.pmu.learning.dto.EmailOtpRequest;
import com.pmu.learning.dto.ForgotPasswordRequest;
import com.pmu.learning.dto.PhoneOtpRequest;
import com.pmu.learning.dto.RegisterRequest;
import com.pmu.learning.dto.ResendOtpRequest;
import com.pmu.learning.dto.ResetPasswordRequest;
import com.pmu.learning.model.VerificationState;
import com.pmu.learning.service.AuthenticationService;
import com.pmu.learning.service.PasswordResetService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthenticationController {

    private final AuthenticationService authService;
    private final PasswordResetService passwordResetService;

    @GetMapping
    public String hello() {
        return "✅ API Notes Spring Boot est opérationnelle !";
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        try {
            authService.register(request);
            return ResponseEntity
                    .ok(new ApiResponse<>(true,
                            "L'utilisateur a été créé avec succès. Un email de vérification a été envoyé à votre adresse email.",
                            VerificationState.EMAIL_PENDING));
        } catch (IllegalArgumentException ex) {
            log.info("ERRRRRRRR", ex.getMessage());

            return ResponseEntity.badRequest().body(
                    new ApiResponse<>(
                            false,
                            ex.getMessage(),
                            VerificationState.EMAIL_PENDING));
        } catch (Exception ex) {
            return ResponseEntity.status(500).body(
                    new ApiResponse<>(
                            false,
                            "Une erreur interne est survenue, veuillez reessayer.",
                            null));
        }
    }

    @PostMapping("/confirm-email-otp")
    public ResponseEntity<?> confirm(@RequestBody EmailOtpRequest request) {
        authService.verifyEmailOtp(request);
        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Email vérifié avec succès. Un code OTP a été envoyé par SMS pour vérification du numéro de téléphone.",
                        VerificationState.PHONE_PENDING));

    }

    @PostMapping("/confirm-phone-otp")
    public ResponseEntity<?> confirm(@RequestBody PhoneOtpRequest request) {
        authService.verifyPhoneOtp(request);
        return ResponseEntity.ok(new ApiResponse<>(
                true,
                "Numéro de téléphone vérifié avec succès. Votre compte est maintenant complètement activé.",
                VerificationState.VERIFIED));
    }

    @PostMapping("/resend-otp")
    public ResponseEntity<?> resendOtp(@RequestBody ResendOtpRequest request) {
        return ResponseEntity.ok(authService.resendOtp(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponse> login(@RequestBody AuthenticationRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<VerificationState>> forgotPassword(@RequestBody ForgotPasswordRequest request) {
        passwordResetService.sendOTP(request);
        return ResponseEntity.ok(new ApiResponse<>(
                true,
                "Un code OTP a été envoyé à votre adresse email ou numéro de téléphone.",
                VerificationState.PASSWORD_RESET_PENDING));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<VerificationState>> resetPassword(@RequestBody ResetPasswordRequest request) {
        passwordResetService.resetPassword(request);
        return ResponseEntity.ok(new ApiResponse<>(
                true,
                "Votre mot de passe a été réinitialisé avec succes",
                VerificationState.PASSWORD_RESET_SUCCESS));
    }

    @PostMapping("/resend-reset-otp")
    public ResponseEntity<ApiResponse<VerificationState>> resendOtp(@RequestBody ForgotPasswordRequest request) {
        passwordResetService.sendOTP(request);
        return ResponseEntity.ok(new ApiResponse<>(
                true,
                "Un nouveau code OTP a été envoyé à votre adresse email ou numéro de téléphone.",
                VerificationState.PASSWORD_RESET_PENDING));
    }
}
