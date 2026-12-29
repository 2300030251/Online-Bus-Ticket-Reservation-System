package com.busconnect.booking.repository;

import com.busconnect.booking.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    Optional<Booking> findByPnrIgnoreCase(String pnr);
    List<Booking> findByUserEmailIgnoreCaseOrderByCreatedAtDesc(String userEmail);
    List<Booking> findAllByOrderByCreatedAtDesc();
    List<Booking> findByScheduleIdOrderByCreatedAtDesc(Long scheduleId);
}
