package com.busconnect.payment.service;

import com.busconnect.payment.dto.PaymentDtos.ProcessPaymentRequest;
import com.busconnect.payment.entity.Payment;
import com.busconnect.payment.kafka.PaymentEventPublisher;
import com.busconnect.payment.repository.PaymentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock private PaymentRepository paymentRepo;
    @Mock private PaymentEventPublisher eventPublisher;
    @InjectMocks private PaymentService service;

    @Test
    void processPaymentSuccessPublishesCompletedEvent() {
        when(paymentRepo.findByBookingId(10L)).thenReturn(Optional.empty());
        when(paymentRepo.save(any(Payment.class))).thenAnswer(inv -> {
            Payment p = inv.getArgument(0);
            p.setId(1L);
            return p;
        });

        var res = service.processPayment(new ProcessPaymentRequest(10L, "BC12345678", new BigDecimal("1050.00"), "UPI", false), "user@test.com");
        assertEquals("SUCCESS", res.status());
        assertEquals("UPI", res.paymentMethod());
        verify(eventPublisher).publishCompleted(any(Payment.class));
    }

    @Test
    void processRefundUpdatesStatusAndPublishesRefundEvent() {
        Payment existing = new Payment();
        existing.setId(2L);
        existing.setBookingId(10L);
        existing.setPnr("BC12345678");
        existing.setUserEmail("user@test.com");
        existing.setAmount(new BigDecimal("1050.00"));
        existing.setStatus("SUCCESS");

        when(paymentRepo.findByBookingId(10L)).thenReturn(Optional.of(existing));
        when(paymentRepo.save(any(Payment.class))).thenAnswer(inv -> inv.getArgument(0));

        var res = service.processRefund(10L, new BigDecimal("945.00"), "Cancelled");
        assertEquals("REFUNDED", res.status());
        assertEquals(new BigDecimal("945.00"), res.refundAmount());
        assertNotNull(res.refundRef());
        verify(eventPublisher).publishRefunded(any(Payment.class));
    }
}
