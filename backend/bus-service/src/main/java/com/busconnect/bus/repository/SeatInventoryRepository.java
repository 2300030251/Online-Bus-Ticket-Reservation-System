package com.busconnect.bus.repository;

import com.busconnect.bus.entity.SeatInventory;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SeatInventoryRepository extends JpaRepository<SeatInventory, Long> {

    List<SeatInventory> findByScheduleIdOrderByDeckAscRowIndexAscColIndexAsc(Long scheduleId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM SeatInventory s WHERE s.schedule.id = :scheduleId AND s.seatNumber IN :seatNumbers")
    List<SeatInventory> findAndLockSeats(
            @Param("scheduleId") Long scheduleId,
            @Param("seatNumbers") List<String> seatNumbers
    );

    long countByScheduleIdAndStatus(Long scheduleId, String status);
}
