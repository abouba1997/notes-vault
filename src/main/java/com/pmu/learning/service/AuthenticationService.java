package com.pmu.learning.service;

import java.time.LocalDateTime;
import java.util.Random;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pmu.learning.dto.ApiResponse;
import com.pmu.learning.dto.AuthenticationRequest;
import com.pmu.learning.dto.AuthenticationResponse;
import com.pmu.learning.dto.EmailOtpRequest;
import com.pmu.learning.dto.PhoneOtpRequest;
import com.pmu.learning.dto.RegisterRequest;
import com.pmu.learning.dto.ResendOtpRequest;
import com.pmu.learning.dto.UserDTO;
import com.pmu.learning.model.OtpChannel;
import com.pmu.learning.model.Role;
import com.pmu.learning.model.User;
import com.pmu.learning.model.VerificationState;
import com.pmu.learning.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AuthenticationService {

    @Value("${otp.expiration:10}")
    private int otpExpiration;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authManager;
    private final JwtService jwtService;
    private final OtpService otpService;

    public void register(RegisterRequest request) {
        String emailOtp = generateOtp();

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Cette adresse email est déjà utilisée.");
        }

        if (userRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            throw new IllegalArgumentException("Ce numéro de téléphone est déjà utilisé.");
        }

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Ce nom d'utilisateur est déjà pris.");
        }

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .phoneNumber(request.getPhoneNumber())
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.USER)
                .isEmailVerified(false)
                .isPhoneVerified(false)
                .emailOtp(emailOtp)
                .emailOtpExpiresAt(nowPlusOtpExpirationMinutes())
                .verificationState(VerificationState.EMAIL_PENDING)
                .build();

        userRepository.save(user);

        // send email OTP
        otpService.sendEmailOtp(user.getEmail(), emailOtp);
    }

    public AuthenticationResponse login(AuthenticationRequest request) {
        try {

            Authentication authentication = authManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getIdentifier(), request.getPassword()));

            User user = (User) authentication.getPrincipal();

            UserDTO userDTO = mapToDTO(user);

            if (!user.isEmailVerified()) {
                String emailOtp = generateOtp();
                user.setEmailOtp(emailOtp);
                user.setEmailOtpExpiresAt(nowPlusOtpExpirationMinutes());

                userRepository.save(user);

                otpService.sendEmailOtp(user.getEmail(), emailOtp);

                return AuthenticationResponse.builder()
                        .token(null)
                        .pendingEmail(userDTO.getEmail())
                        .verificationState(VerificationState.EMAIL_PENDING)
                        .build();
            }

            if (!user.isPhoneVerified()) {
                String phoneOtp = generateOtp();
                user.setPhoneOtp(phoneOtp);
                user.setPhoneOtpExpiresAt(nowPlusOtpExpirationMinutes());

                userRepository.save(user);

                otpService.sendPhoneOtp(user.getPhoneNumber(), phoneOtp);

                return AuthenticationResponse.builder()
                        .token(null)
                        .pendingPhone(userDTO.getPhoneNumber())
                        .verificationState(VerificationState.PHONE_PENDING)
                        .build();
            }

            String token = jwtService.generateToken(user);
            userRepository.save(user);

            return AuthenticationResponse.builder()
                    .token(token)
                    .user(userDTO)
                    .verificationState(VerificationState.VERIFIED)
                    .build();

        } catch (Exception ex) {
            return AuthenticationResponse.builder()
                    .build();
        }

    }

    private UserDTO mapToDTO(User user) {
        return UserDTO.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .username(user.getUsername())
                .role(user.getRole())
                .verificationState(user.getVerificationState())
                .build();
    }

    public void verifyEmailOtp(EmailOtpRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur non trouvé"));

        if (user.getEmailOtpExpiresAt() == null || user.getEmailOtpExpiresAt().isBefore(LocalDateTime.now())) {
            throw new IllegalStateException(
                    "Le code OTP envoyé par e-mail a expiré. Veuillez en demander un nouveau.");
        }

        if (!user.getEmailOtp().equals(request.getOtp())) {
            throw new IllegalArgumentException("Code OTP non valide");
        }

        user.setEmailVerified(true);
        user.setEmailOtp(null);
        user.setEmailOtpExpiresAt(null);
        user.setVerificationState(VerificationState.PHONE_PENDING);

        String phoneOtp = generateOtp();
        user.setPhoneOtp(phoneOtp);
        user.setPhoneOtpExpiresAt(nowPlusOtpExpirationMinutes());

        userRepository.save(user);

        otpService.sendPhoneOtp(user.getPhoneNumber(), phoneOtp);
    }

    public void verifyPhoneOtp(PhoneOtpRequest request) {
        User user = userRepository.findByPhoneNumber(request.getPhoneNumber())
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur non trouvé"));

        if (user.getPhoneOtpExpiresAt() == null || user.getPhoneOtpExpiresAt().isBefore(LocalDateTime.now())) {
            throw new IllegalStateException("Le code OTP envoyé par SMS a expiré. Veuillez en demander un nouveau.");
        }

        if (!user.getPhoneOtp().equals(request.getOtp())) {
            throw new IllegalArgumentException("Code OTP non valide");
        }

        user.setPhoneVerified(true);
        user.setPhoneOtp(null);
        user.setPhoneOtpExpiresAt(null);
        user.setVerificationState(VerificationState.VERIFIED);

        userRepository.save(user);
    }

    public ApiResponse<Void> resendOtp(ResendOtpRequest request) {
        User user = userRepository
                .findByEmailOrPhoneNumberOrUsername(
                        request.getIdentifier(),
                        request.getIdentifier(),
                        request.getIdentifier())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        String otp = generateOtp();
        String channelMessage;

        if (user.isEmailVerified() && user.isPhoneVerified()) {
            return new ApiResponse<>(
                    false,
                    "Votre compte est déjà vérifié. Aucune action n'est nécessaire.",
                    null);
        }

        if (request.getChannel() == OtpChannel.EMAIL) {
            if (user.isEmailVerified()) {
                return new ApiResponse<>(false, "L'adresse e-mail est déjà vérifiée.", null);
            }
            user.setEmailOtp(otp);
            user.setEmailOtpExpiresAt(nowPlusOtpExpirationMinutes());
            otpService.sendEmailOtp(user.getEmail(), otp);
            channelMessage = "e-mail";
        } else if (request.getChannel() == OtpChannel.PHONE) {
            if (user.isPhoneVerified()) {
                return new ApiResponse<>(false, "Le numéro de téléphone est déjà vérifié.", null);
            }
            user.setPhoneOtp(otp);
            user.setPhoneOtpExpiresAt(nowPlusOtpExpirationMinutes());
            otpService.sendPhoneOtp(user.getPhoneNumber(), otp);
            channelMessage = "téléphone";
        } else {
            throw new IllegalArgumentException("Canal OTP non pris en charge.");
        }

        userRepository.save(user);

        return new ApiResponse<>(
                true,
                "Un nouveau code OTP a été envoyé par " + channelMessage + ".",
                null);
    }

    private String generateOtp() {
        return String.format("%06d", new Random().nextInt(999999));
    }

    private LocalDateTime nowPlusOtpExpirationMinutes() {
        return LocalDateTime.now().plusMinutes(otpExpiration);
    }
}
