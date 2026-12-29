package com.busconnect.bus.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class BusDtos {

    public record OperatorRequest(
            @NotBlank String companyName,
            @NotBlank @Email String contactEmail,
            String contactPhone,
            String licenseNumber
    ) {}

    public record OperatorResponse(
            Long id, String companyName, String ownerEmail, String contactEmail,
            String contactPhone, String licenseNumber, BigDecimal rating, String status
    ) {}

    public record BusRequest(
            @NotNull Long operatorId,
            @NotBlank String busNumber,
            @NotBlank String busName,
            @NotBlank String busType,
            @NotNull @Min(12) @Max(60) Integer totalSeats,
            String deckLayout,
            String amenities
    ) {}

    public record BusResponse(
            Long id, Long operatorId, String operatorName, BigDecimal operatorRating,
            String busNumber, String busName, String busType, Integer totalSeats,
            String deckLayout, String amenities, boolean active
    ) {}

    public record RouteRequest(
            @NotBlank String sourceCity,
            @NotBlank String destinationCity,
            @NotNull @Min(10) Integer distanceKm,
            @NotNull @Min(15) Integer durationMinutes,
            String boardingPoints,
            String droppingPoints
    ) {}

    public record RouteResponse(
            Long id, String sourceCity, String destinationCity, Integer distanceKm,
            Integer durationMinutes, List<String> boardingPoints, List<String> droppingPoints
    ) {}

    public record ScheduleRequest(
            @NotNull Long busId,
            @NotNull Long routeId,
            @NotNull LocalDate travelDate,
            @NotNull LocalTime departureTime,
            @NotNull LocalTime arrivalTime,
            @NotNull @DecimalMin("50.00") BigDecimal fare
    ) {}

    public record ScheduleStatusRequest(@NotBlank String status) {}

    public record ScheduleResponse(
            Long id, Long busId, String busName, String busNumber, String busType,
            String deckLayout, String amenities, Long operatorId, String operatorName,
            BigDecimal operatorRating, Long routeId, String sourceCity, String destinationCity,
            Integer distanceKm, Integer durationMinutes, List<String> boardingPoints,
            List<String> droppingPoints, LocalDate travelDate, LocalTime departureTime,
            LocalTime arrivalTime, BigDecimal fare, Integer totalSeats, Integer availableSeats,
            String status
    ) {}

    public record SeatResponse(
            Long id, String seatNumber, String deck, String seatType,
            Integer rowIndex, Integer colIndex, BigDecimal fare, String status
    ) {}

    public record SeatActionRequest(
            @NotEmpty List<String> seatNumbers,
            String pnr
    ) {}

    public record SeatActionResponse(
            Long scheduleId, List<String> seatNumbers, BigDecimal totalFare,
            Integer availableSeats, String status, String message
    ) {}
}
