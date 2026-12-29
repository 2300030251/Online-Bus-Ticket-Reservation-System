package com.busconnect.booking.trip;

import java.math.BigDecimal;
import java.time.LocalTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "trips")
public class Trip {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String busName;
    private String origin;
    private String destination;
    private LocalTime departureTime;
    private BigDecimal fare;
    private int availableSeats;

    protected Trip() {
    }

    public Trip(String busName, String origin, String destination, LocalTime departureTime,
                BigDecimal fare, int availableSeats) {
        this.busName = busName;
        this.origin = origin;
        this.destination = destination;
        this.departureTime = departureTime;
        this.fare = fare;
        this.availableSeats = availableSeats;
    }

    public Long getId() {
        return id;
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

    public LocalTime getDepartureTime() {
        return departureTime;
    }

    public BigDecimal getFare() {
        return fare;
    }

    public int getAvailableSeats() {
        return availableSeats;
    }

    public void reserve(int seats) {
        if (seats < 1 || seats > availableSeats) {
            throw new IllegalArgumentException("Requested seats are not available");
        }
        availableSeats -= seats;
    }
}
