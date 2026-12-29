package com.busconnect.booking.controller;

import com.busconnect.booking.dto.BookingDtos.*;
import com.busconnect.booking.service.BookingService;
import io.jsonwebtoken.Claims;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
@Tag(name = "Bookings", description = "Create, View, Confirm & Cancel Bus Ticket Bookings")
public class BookingController {

    private final BookingService service;

    public BookingController(BookingService service) {
        this.service = service;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("service", "booking-service", "status", "UP");
    }

    @PostMapping
    @Operation(summary = "Create a new booking and lock selected seats")
    public ResponseEntity<BookingResponse> createBooking(
            @Valid @RequestBody CreateBookingRequest request,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader,
            Authentication auth
    ) {
        Claims claims = auth.getCredentials() instanceof Claims c ? c : null;
        Long userId = claims != null && claims.get("userId") != null ? ((Number) claims.get("userId")).longValue() : null;
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.createBooking(request, userId, auth.getName(), authHeader));
    }

    @GetMapping("/my")
    @Operation(summary = "List bookings belonging to the current user")
    public List<BookingResponse> myBookings(Authentication auth) {
        return service.getMyBookings(auth.getName());
    }

    @GetMapping("/pnr/{pnr}")
    @Operation(summary = "Public PNR lookup for ticket verification")
    public BookingResponse getByPnr(@PathVariable String pnr) {
        return service.getByPnr(pnr);
    }

    @GetMapping("/{id}")
    public BookingResponse getById(@PathVariable Long id, Authentication auth) {
        boolean privileged = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_OPERATOR"));
        return service.getById(id, auth.getName(), privileged);
    }

    @PostMapping("/{id}/confirm")
    @Operation(summary = "Confirm booking after successful payment")
    public BookingResponse confirm(@PathVariable Long id) {
        return service.confirmBooking(id);
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "Cancel booking, release seats & trigger tiered refund")
    public BookingResponse cancel(
            @PathVariable Long id,
            @RequestBody(required = false) CancelBookingRequest request,
            Authentication auth
    ) {
        boolean isAdmin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        return service.cancelBooking(id, auth.getName(), isAdmin, request);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','OPERATOR')")
    @Operation(summary = "List all bookings (ADMIN / OPERATOR)")
    public List<BookingResponse> allBookings() {
        return service.getAllBookings();
    }
}
