package com.pmu.learning.service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pmu.learning.dto.ForgotPasswordRequest;
import com.pmu.learning.dto.ResetPasswordRequest;
import com.pmu.learning.model.OtpChannel;
import com.pmu.learning.model.PasswordReset;
import com.pmu.learning.model.User;
import com.pmu.learning.repository.PasswordResetRepository;
import com.pmu.learning.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PasswordResetService {

    private final PasswordResetRepository passwordResetRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public void sendOTP(ForgotPasswordRequest request) {
        Optional<User> userOpt = userRepository.findByEmailOrPhoneNumberOrUsername(request.getIdentifier(),
                request.getIdentifier(),
                request.getIdentifier());
        if (userOpt.isEmpty())
            throw new RuntimeException("Utilisateur non trouvé");

        User user = userOpt.get();
        passwordResetRepository.deleteByUser(user);

        String otp = String.format("%06d", new Random().nextInt(999999));
        LocalDateTime expiry = LocalDateTime.now().plusMinutes(5);

        PasswordReset resetOTP = new PasswordReset(null, otp, user, expiry);
        passwordResetRepository.save(resetOTP);

        // Replace this with your actual SMS/email service
        OtpChannel channel = isEmail(request.getIdentifier()) ? OtpChannel.EMAIL : OtpChannel.PHONE;

        sendOtpToChannel(channel, otp, user);
    }

    private void sendOtpToChannel(OtpChannel channel, String otp, User user) {
        if (channel == OtpChannel.EMAIL) {
            log.info("🔐 OTP envoyé pour la réinitialisation à l'email: {} | OTP = {}", user.getEmail(), otp);
        } else if (channel == OtpChannel.PHONE) {
            log.info("🔐 OTP envoyé pour la réinitialisation au numéro: {} | OTP = {}", user.getPhoneNumber(), otp);
        } else {
            log.warn("⚠️ Canal OTP non pris en charge pour l'utilisateur: {}", user.getId());
        }
    }

    private Boolean isEmail(String input) {
        return input.contains("@") && input.contains(".");
    }

    public void resetPassword(ResetPasswordRequest request) {
        PasswordReset resetToken = passwordResetRepository.findByOtp(request.getOtp())
                .orElseThrow(() -> new RuntimeException("Le code OTP est expiré ou incorrect"));

        if (resetToken.isExpired()) {
            throw new RuntimeException("Le code OTP est expiré ou incorrect");
        }

        User user = resetToken.getUser();
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        passwordResetRepository.delete(resetToken);
    }
}
