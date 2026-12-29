package com.busconnect.booking.service;

import com.busconnect.booking.client.BusServiceClient;
import com.busconnect.booking.dto.BookingDtos.*;
import com.busconnect.booking.entity.Booking;
import com.busconnect.booking.kafka.BookingEventPublisher;
import com.busconnect.booking.repository.BookingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock private BookingRepository bookingRepo;
    @Mock private BusServiceClient busClient;
    @Mock private BookingEventPublisher eventPublisher;
    @InjectMocks private BookingService bookingService;

    @Test
    void createBookingLocksSeatsAddsGstAndPublishesKafkaEvent() {
        when(busClient.getSchedule(1L)).thenReturn(Map.of(
                "busName", "Deccan Royal Volvo",
                "busNumber", "TS09BC1001",
                "operatorName", "Deccan Travels",
                "sourceCity", "Hyderabad",
                "destinationCity", "Bengaluru",
                "travelDate", LocalDate.now().plusDays(2).toString(),
                "departureTime", "21:30:00",
                "arrivalTime", "06:30:00"
        ));
        when(busClient.lockSeats(eq(1L), eq(List.of("L1")), anyString(), any())).thenReturn(new BigDecimal("1000.00"));
        when(bookingRepo.save(any(Booking.class))).thenAnswer(inv -> {
            Booking b = inv.getArgument(0);
            b.setId(42L);
            return b;
        });

        var res = bookingService.createBooking(
                new CreateBookingRequest(1L, "Ameerpet", "Majestic",
                        List.of(new PassengerInput("L1", "Priya Sharma", 24, "FEMALE"))),
                3L, "passenger@busconnect.local", "Bearer tok"
        );

        assertEquals(new BigDecimal("1000.00"), res.baseFare());
        assertEquals(new BigDecimal("50.00"), res.taxAmount());
        assertEquals(new BigDecimal("1050.00"), res.totalAmount());
        assertEquals("PENDING_PAYMENT", res.status());
        assertTrue(res.pnr().startsWith("BC"));
        verify(eventPublisher).publishBookingCreated(any(Booking.class));
    }

    @Test
    void calculateRefundAppliesTieredPolicy() {
        BigDecimal total = new BigDecimal("1000.00");
        assertEquals(new BigDecimal("900.00"),
                bookingService.calculateRefundAmount(total, LocalDate.now().plusDays(3), LocalTime.of(12, 0)));
        assertEquals(new BigDecimal("0.00"),
                bookingService.calculateRefundAmount(total, LocalDate.now().minusDays(1), LocalTime.of(12, 0)));
    }
}
