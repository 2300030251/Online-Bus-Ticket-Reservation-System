package com.busconnect.booking.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public class BookingDtos {

    public record PassengerInput(
            @NotBlank String seatNumber,
            @NotBlank String fullName,
            @NotNull @Min(1) @Max(120) Integer age,
            @NotBlank String gender
    ) {}

    public record CreateBookingRequest(
            @NotNull Long scheduleId,
            String boardingPoint,
            String droppingPoint,
            @NotEmpty @Valid List<PassengerInput> passengers
    ) {}

    public record CancelBookingRequest(String reason) {}

    public record PassengerResponse(Long id, String seatNumber, String fullName, Integer age, String gender) {}

    public record BookingResponse(
            Long id, String pnr, Long userId, String userEmail, Long scheduleId,
            String busName, String busNumber, String operatorName,
            String sourceCity, String destinationCity, LocalDate travelDate,
            LocalTime departureTime, LocalTime arrivalTime,
            String boardingPoint, String droppingPoint,
            List<String> seatNumbers, Integer seatCount,
            BigDecimal baseFare, BigDecimal taxAmount, BigDecimal totalAmount,
            String status, String paymentStatus, String refundStatus, BigDecimal refundAmount,
            String cancellationReason, LocalDateTime cancelledAt, LocalDateTime createdAt,
            List<PassengerResponse> passengers
    ) {}
}
