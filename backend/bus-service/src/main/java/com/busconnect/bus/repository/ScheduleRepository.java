package com.busconnect.bus.repository;

import com.busconnect.bus.entity.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface ScheduleRepository extends JpaRepository<Schedule, Long> {

    @Query("""
            SELECT s FROM Schedule s
            WHERE LOWER(s.route.sourceCity) = LOWER(:source)
              AND LOWER(s.route.destinationCity) = LOWER(:destination)
              AND (:travelDate IS NULL OR s.travelDate = :travelDate)
              AND (:busType IS NULL OR UPPER(s.bus.busType) = UPPER(:busType))
              AND s.status = 'SCHEDULED'
              AND s.bus.active = true
            ORDER BY s.travelDate ASC, s.departureTime ASC
            """)
    List<Schedule> searchSchedules(
            @Param("source") String source,
            @Param("destination") String destination,
            @Param("travelDate") LocalDate travelDate,
            @Param("busType") String busType
    );

    boolean existsByBusIdAndRouteIdAndTravelDateAndDepartureTime(
            Long busId, Long routeId, LocalDate travelDate, LocalTime departureTime
    );

    List<Schedule> findByTravelDateGreaterThanEqualOrderByTravelDateAscDepartureTimeAsc(LocalDate date);
}
