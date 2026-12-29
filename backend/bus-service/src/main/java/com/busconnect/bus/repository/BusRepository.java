package com.busconnect.bus.repository;

import com.busconnect.bus.entity.Bus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface BusRepository extends JpaRepository<Bus, Long> {
    Optional<Bus> findByBusNumberIgnoreCase(String busNumber);
}
