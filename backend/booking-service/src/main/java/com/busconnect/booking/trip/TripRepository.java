package com.busconnect.booking.trip;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TripRepository extends JpaRepository<Trip, Long> {
    List<Trip> findByOriginIgnoreCaseAndDestinationIgnoreCase(String origin, String destination);
}
