package com.busconnect.bus.service;

import com.busconnect.bus.dto.BusDtos.SeatActionRequest;
import com.busconnect.bus.entity.*;
import com.busconnect.bus.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BusCatalogServiceTest {

    @Mock private BusOperatorRepository operatorRepo;
    @Mock private BusRepository busRepo;
    @Mock private RouteRepository routeRepo;
    @Mock private ScheduleRepository scheduleRepo;
    @Mock private SeatInventoryRepository seatRepo;
    @InjectMocks private BusCatalogService service;

    @Test
    void lockSeatsCalculatesTotalFareAndPreventsDoubleBooking() {
        Bus bus = new Bus();
        bus.setTotalSeats(30);
        Schedule schedule = new Schedule();
        schedule.setId(1L);
        schedule.setBus(bus);
        schedule.setStatus("SCHEDULED");

        SeatInventory l1 = new SeatInventory();
        l1.setSeatNumber("L1");
        l1.setFare(BigDecimal.valueOf(1000));
        l1.setStatus("AVAILABLE");

        SeatInventory l2 = new SeatInventory();
        l2.setSeatNumber("L2");
        l2.setFare(BigDecimal.valueOf(1000));
        l2.setStatus("AVAILABLE");

        when(scheduleRepo.findById(1L)).thenReturn(Optional.of(schedule));
        when(seatRepo.findAndLockSeats(1L, List.of("L1", "L2"))).thenReturn(List.of(l1, l2));
        when(seatRepo.countByScheduleIdAndStatus(1L, "BOOKED")).thenReturn(0L);
        when(seatRepo.countByScheduleIdAndStatus(1L, "LOCKED")).thenReturn(2L);

        var res = service.lockSeats(1L, new SeatActionRequest(List.of("L1", "L2"), "BC123456"));
        assertEquals(BigDecimal.valueOf(2000), res.totalFare());
        assertEquals("LOCKED", res.status());
        assertEquals(28, res.availableSeats());

        // Attempting to lock already-BOOKED seat should fail
        l1.setStatus("BOOKED");
        l1.setLockedByPnr("OTHER");
        assertThrows(IllegalArgumentException.class, () ->
                service.lockSeats(1L, new SeatActionRequest(List.of("L1", "L2"), "NEWPNR")));
    }
}
