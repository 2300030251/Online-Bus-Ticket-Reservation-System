package com.busconnect.user.controller;

import com.busconnect.user.dto.UserDtos.*;
import com.busconnect.user.service.UserProfileService;
import io.jsonwebtoken.Claims;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Users", description = "User Profiles, Saved Passengers & Admin Directory")
public class UserController {

    private final UserProfileService userService;

    public UserController(UserProfileService userService) {
        this.userService = userService;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("service", "user-service", "status", "UP");
    }

    @GetMapping("/me")
    @Operation(summary = "Get current user profile (auto-creates if not yet synced)")
    public ProfileResponse getMyProfile(Authentication auth) {
        Claims claims = auth.getCredentials() instanceof Claims c ? c : null;
        Long authUserId = claims != null && claims.get("userId") != null ? ((Number) claims.get("userId")).longValue() : null;
        String fullName = claims != null ? claims.get("fullName", String.class) : auth.getName();
        String role = claims != null ? claims.get("role", String.class) : "PASSENGER";
        return userService.getOrCreateProfile(auth.getName(), authUserId, fullName, role);
    }

    @PutMapping("/me")
    @Operation(summary = "Update current user profile")
    public ProfileResponse updateMyProfile(Authentication auth, @Valid @RequestBody UpdateProfileRequest request) {
        return userService.updateProfile(auth.getName(), request);
    }

    @GetMapping("/me/passengers")
    @Operation(summary = "List saved co-passengers for quick checkout")
    public List<SavedPassengerResponse> getSavedPassengers(Authentication auth) {
        return userService.getSavedPassengers(auth.getName());
    }

    @PostMapping("/me/passengers")
    @Operation(summary = "Add a saved passenger")
    public ResponseEntity<SavedPassengerResponse> addSavedPassenger(
            Authentication auth,
            @Valid @RequestBody SavedPassengerRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.addSavedPassenger(auth.getName(), request));
    }

    @DeleteMapping("/me/passengers/{id}")
    @Operation(summary = "Delete a saved passenger")
    public Map<String, String> deleteSavedPassenger(Authentication auth, @PathVariable Long id) {
        userService.deleteSavedPassenger(auth.getName(), id);
        return Map.of("message", "Saved passenger removed");
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "List all user profiles (ADMIN only)")
    public List<ProfileResponse> listAll() {
        return userService.listAllProfiles();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get user profile by ID (ADMIN only)")
    public ProfileResponse getById(@PathVariable Long id) {
        return userService.getById(id);
    }
}
