package com.busconnect.auth.controller;

import com.busconnect.auth.dto.AuthDtos.*;
import com.busconnect.auth.service.AuthService;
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
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Register, Login, JWT Refresh, Logout & Admin Account Controls")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("service", "auth-service", "status", "UP");
    }

    @PostMapping("/register")
    @Operation(summary = "Register a new Passenger or Operator account")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/login")
    @Operation(summary = "Authenticate and receive access + refresh JWT tokens")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/refresh")
    @Operation(summary = "Rotate refresh token and issue a new JWT pair")
    public AuthResponse refresh(@Valid @RequestBody RefreshRequest request) {
        return authService.refresh(request);
    }

    @PostMapping("/logout")
    @Operation(summary = "Revoke a refresh token")
    public Map<String, String> logout(@RequestBody(required = false) RefreshRequest request) {
        authService.logout(request != null ? request.refreshToken() : null);
        return Map.of("message", "Logged out successfully");
    }

    @GetMapping("/me")
    @Operation(summary = "Get current authenticated user account")
    public UserSummary me(Authentication authentication) {
        return authService.getCurrentUser(authentication.getName());
    }

    @GetMapping("/validate")
    @Operation(summary = "Validate current Bearer token")
    public Map<String, Object> validate(Authentication authentication) {
        UserSummary summary = authService.getCurrentUser(authentication.getName());
        return Map.of("valid", true, "user", summary);
    }

    @PostMapping("/change-password")
    @Operation(summary = "Change current user password")
    public Map<String, String> changePassword(
            Authentication authentication,
            @Valid @RequestBody ChangePasswordRequest request
    ) {
        authService.changePassword(authentication.getName(), request);
        return Map.of("message", "Password updated successfully");
    }

    @GetMapping("/admin/users")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "List all registered accounts (ADMIN only)")
    public List<UserSummary> listUsers() {
        return authService.listAllUsers();
    }

    @PatchMapping("/admin/users/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Activate or deactivate a user account (ADMIN only)")
    public UserSummary updateStatus(@PathVariable Long id, @RequestBody StatusUpdateRequest request) {
        return authService.updateUserStatus(id, request.active());
    }
}
