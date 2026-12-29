package com.busconnect.user.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class UserDtos {
    public record ProfileResponse(
            Long id, Long authUserId, String fullName, String email, String phone,
            String gender, LocalDate dateOfBirth, String address, String city,
            String state, String role, LocalDateTime createdAt, LocalDateTime updatedAt
    ) {}

    public record UpdateProfileRequest(
            @NotBlank @Size(max = 120) String fullName,
            @Size(max = 20) String phone,
            @Size(max = 20) String gender,
            LocalDate dateOfBirth,
            @Size(max = 255) String address,
            @Size(max = 80) String city,
            @Size(max = 80) String state
    ) {}

    public record SavedPassengerRequest(
            @NotBlank @Size(max = 120) String fullName,
            @NotNull @Min(1) @Max(120) Integer age,
            @NotBlank @Size(max = 20) String gender,
            @Size(max = 40) String idProofType,
            @Size(max = 60) String idProofNumber
    ) {}

    public record SavedPassengerResponse(
            Long id, String fullName, Integer age, String gender,
            String idProofType, String idProofNumber, LocalDateTime createdAt
    ) {}
}
