package com.busconnect.booking.booking;

import java.time.LocalDate;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.busconnect.booking.trip.Trip;
import com.busconnect.booking.trip.TripRepository;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {
    private final BookingRepository bookings;
    private final TripRepository trips;
    private final BookingService bookingService;

    public BookingController(BookingRepository bookings, TripRepository trips, BookingService bookingService) {
        this.bookings = bookings;
        this.trips = trips;
        this.bookingService = bookingService;
    }

    @GetMapping("/trips")
    public List<Trip> searchTrips(@RequestParam String origin, @RequestParam String destination) {
        if (origin.isBlank() || destination.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Origin and destination are required");
        }
        return trips.findByOriginIgnoreCaseAndDestinationIgnoreCase(origin.trim(), destination.trim());
    }

    @PostMapping
    public Booking createBooking(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CreateBookingRequest request) {
        Trip trip = trips.findById(request.tripId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Trip not found"));
        try {
            return bookingService.book(jwt.getSubject(), trip, request.travelDate(), request.seats());
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, exception.getMessage());
        }
    }

    @GetMapping
    public List<Booking> myBookings(@AuthenticationPrincipal Jwt jwt) {
        return bookings.findByUserEmailOrderByBookedAtDesc(jwt.getSubject());
    }

    public record CreateBookingRequest(
            @NotNull Long tripId,
            @NotNull LocalDate travelDate,
            @Min(1) int seats) {
    }
}
