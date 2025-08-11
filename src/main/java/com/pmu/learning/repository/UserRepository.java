package com.pmu.learning.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.pmu.learning.model.User;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByEmail(String email);

    Optional<User> findByPhoneNumber(String phoneNumber);

    Optional<User> findByUsername(String username);

    // Auth login by any credential
    Optional<User> findByEmailOrPhoneNumberOrUsername(String email, String phone, String username);

    boolean existsByEmail(String email);

    boolean existsByPhoneNumber(String phoneNumber);

    boolean existsByUsername(String username);
}
