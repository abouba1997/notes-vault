package com.pmu.learning.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.pmu.learning.dto.UpdateUserRequest;
import com.pmu.learning.model.User;
import com.pmu.learning.service.CurrentUserService;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class UserController {

    private final CurrentUserService userService;

    @GetMapping("/profile")
    public ResponseEntity<User> getProfile() {
        return ResponseEntity.ok(userService.getUserProfile());
    }

    @PatchMapping("/profile")
    public ResponseEntity<User> updateProfile(UpdateUserRequest request) {
        return ResponseEntity.ok(userService.updateUserProfile(request));
    }

    @DeleteMapping("/profile")
    public ResponseEntity<Void> deleteProfile() {
        userService.deleteUserProfile();
        return ResponseEntity.noContent().build();
    }

}
