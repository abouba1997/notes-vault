package com.pmu.learning.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.pmu.learning.model.PasswordReset;
import com.pmu.learning.model.User;

public interface PasswordResetRepository extends JpaRepository<PasswordReset, UUID> {
    Optional<PasswordReset> findByOtp(String otp);

    @Modifying
    @Transactional
    @Query("DELETE FROM PasswordReset p WHERE p.user = :user")
    void deleteByUser(@Param("user") User user);

}
