package com.busconnect.booking.booking;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import com.busconnect.booking.trip.Trip;

@Entity
@Table(name = "ticket_bookings")
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String userEmail;
    private Long tripId;
    private String busName;
    private String origin;
    private String destination;
    private LocalDate travelDate;
    private int seats;
    private BigDecimal totalFare;
    private Instant bookedAt;

    protected Booking() {
    }

    public Booking(String userEmail, Trip trip, LocalDate travelDate, int seats) {
        this.userEmail = userEmail;
        this.tripId = trip.getId();
        this.busName = trip.getBusName();
        this.origin = trip.getOrigin();
        this.destination = trip.getDestination();
        this.travelDate = travelDate;
        this.seats = seats;
        this.totalFare = trip.getFare().multiply(BigDecimal.valueOf(seats));
        this.bookedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public Long getTripId() {
        return tripId;
    }

    public String getBusName() {
        return busName;
    }

    public String getOrigin() {
        return origin;
    }

    public String getDestination() {
        return destination;
    }

    public LocalDate getTravelDate() {
        return travelDate;
    }

    public int getSeats() {
        return seats;
    }

    public BigDecimal getTotalFare() {
        return totalFare;
    }

    public Instant getBookedAt() {
        return bookedAt;
    }
}
