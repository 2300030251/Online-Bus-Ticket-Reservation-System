package com.busconnect.auth.dto;

import com.busconnect.auth.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public class AuthDtos {

    public record RegisterRequest(
            @NotBlank(message = "Full name is required")
            @Size(min = 2, max = 120)
            String fullName,
            @NotBlank(message = "Email is required")
            @Email(message = "Enter a valid email address")
            String email,
            @Size(max = 20)
            String phone,
            @NotBlank(message = "Password is required")
            @Size(min = 6, max = 64, message = "Password must be at least 6 characters")
            String password,
            String role
    ) {}

    public record LoginRequest(
            @NotBlank(message = "Email is required")
            @Email(message = "Enter a valid email address")
            String email,
            @NotBlank(message = "Password is required")
            String password
    ) {}

    public record RefreshRequest(
            @NotBlank(message = "Refresh token is required")
            String refreshToken
    ) {}

    public record ChangePasswordRequest(
            @NotBlank String currentPassword,
            @NotBlank @Size(min = 6, max = 64) String newPassword
    ) {}

    public record StatusUpdateRequest(boolean active) {}

    public record UserSummary(
            Long id,
            String fullName,
            String email,
            String phone,
            Role role,
            boolean active,
            LocalDateTime createdAt
    ) {}

    public record AuthResponse(
            String accessToken,
            String refreshToken,
            String tokenType,
            long expiresInMs,
            UserSummary user
    ) {}
}
