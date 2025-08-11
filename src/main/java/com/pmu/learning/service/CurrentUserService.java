package com.pmu.learning.service;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pmu.learning.dto.UpdateUserRequest;
import com.pmu.learning.model.User;
import com.pmu.learning.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CurrentUserService {
    private final UserRepository userRepository;

    public User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur connecté introuvable"));
    }

    public User getAuthenticatedUser() {
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    public User getUserProfile() {
        return getAuthenticatedUser();
    }

    @Transactional
    public User updateUserProfile(UpdateUserRequest request) {
        User user = getAuthenticatedUser();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPhoneNumber(request.getPhoneNumber());
        user.setPassword(request.getPassword());
        user.setRole(request.getRole());

        return userRepository.save(user);
    }

    @Transactional
    public void deleteUserProfile() {
        User user = getAuthenticatedUser();
        userRepository.deleteById(user.getId());
    }
}
