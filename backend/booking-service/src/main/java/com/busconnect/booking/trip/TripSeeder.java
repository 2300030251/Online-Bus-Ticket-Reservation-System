package com.busconnect.booking.trip;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class TripSeeder implements CommandLineRunner {
    private final TripRepository trips;

    public TripSeeder(TripRepository trips) {
        this.trips = trips;
    }

    @Override
    public void run(String... args) {
        if (trips.count() == 0) {
            trips.saveAll(List.of(
                    new Trip("CityLine Express", "Hyderabad", "Vijayawada", LocalTime.of(8, 30),
                            new BigDecimal("650.00"), 36),
                    new Trip("Deccan Travels", "Hyderabad", "Vijayawada", LocalTime.of(21, 0),
                            new BigDecimal("820.00"), 28),
                    new Trip("Coastal Cruiser", "Vijayawada", "Hyderabad", LocalTime.of(9, 15),
                            new BigDecimal("680.00"), 32),
                    new Trip("Metro Sleeper", "Bengaluru", "Chennai", LocalTime.of(22, 15),
                            new BigDecimal("950.00"), 30)));
        }
    }
}
