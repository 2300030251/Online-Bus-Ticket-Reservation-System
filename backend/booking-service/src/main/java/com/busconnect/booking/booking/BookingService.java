package com.busconnect.booking.booking;

import java.time.LocalDate;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.busconnect.booking.trip.Trip;
import com.busconnect.booking.trip.TripRepository;

@Service
public class BookingService {
    private final BookingRepository bookings;
    private final TripRepository trips;
    private final KafkaTemplate<String, BookingCreatedEvent> kafkaTemplate;

    public BookingService(BookingRepository bookings, TripRepository trips,
                          KafkaTemplate<String, BookingCreatedEvent> kafkaTemplate) {
        this.bookings = bookings;
        this.trips = trips;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Transactional
    public Booking book(String email, Trip trip, LocalDate travelDate, int seats) {
        if (travelDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Travel date cannot be in the past");
        }
        trip.reserve(seats);
        trips.save(trip);
        Booking booking = bookings.save(new Booking(email, trip, travelDate, seats));
        kafkaTemplate.send("booking.created", booking.getId().toString(),
                new BookingCreatedEvent(booking.getId(), email, trip.getId(), seats));
        return booking;
    }

    public record BookingCreatedEvent(Long bookingId, String userEmail, Long tripId, int seats) {
    }
}
