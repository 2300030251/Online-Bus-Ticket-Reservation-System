package com.busconnect.booking.trip;

import java.math.BigDecimal;
import java.time.LocalTime;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TripTest {
    @Test
    void reservationReducesAvailableSeats() {
        Trip trip = new Trip("CityLine Express", "Hyderabad", "Vijayawada",
                LocalTime.of(8, 30), new BigDecimal("650.00"), 3);

        trip.reserve(2);

        assertEquals(1, trip.getAvailableSeats());
    }

    @Test
    void reservationCannotExceedAvailabilityOrBeEmpty() {
        Trip trip = new Trip("CityLine Express", "Hyderabad", "Vijayawada",
                LocalTime.of(8, 30), new BigDecimal("650.00"), 1);

        assertThrows(IllegalArgumentException.class, () -> trip.reserve(2));
        assertThrows(IllegalArgumentException.class, () -> trip.reserve(0));
        assertEquals(1, trip.getAvailableSeats());
    }
}
