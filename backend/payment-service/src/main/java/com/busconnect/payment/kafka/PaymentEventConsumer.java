package com.busconnect.payment.kafka;

import com.busconnect.payment.service.PaymentService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;

@Component
public class PaymentEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(PaymentEventConsumer.class);

    private final PaymentService paymentService;
    private final ObjectMapper objectMapper;

    public PaymentEventConsumer(PaymentService paymentService, ObjectMapper objectMapper) {
        this.paymentService = paymentService;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "booking.created", groupId = "payment-service-group")
    public void onBookingCreated(String message) {
        try {
            Map<String, Object> data = objectMapper.readValue(message, new TypeReference<>() {});
            Long bookingId = ((Number) data.get("bookingId")).longValue();
            String pnr = (String) data.get("pnr");
            String email = (String) data.get("userEmail");
            BigDecimal amount = new BigDecimal(String.valueOf(data.get("totalAmount")));
            paymentService.recordPendingPayment(bookingId, pnr, email, amount);
            log.info("Recorded pending payment from booking.created for PNR {}", pnr);
        } catch (Exception ex) {
            log.error("Failed processing booking.created event: {}", ex.getMessage());
        }
    }

    @KafkaListener(topics = "booking.cancelled", groupId = "payment-service-group")
    public void onBookingCancelled(String message) {
        try {
            Map<String, Object> data = objectMapper.readValue(message, new TypeReference<>() {});
            Long bookingId = ((Number) data.get("bookingId")).longValue();
            BigDecimal refundAmount = data.get("refundAmount") != null
                    ? new BigDecimal(String.valueOf(data.get("refundAmount"))) : BigDecimal.ZERO;
            if (refundAmount.compareTo(BigDecimal.ZERO) > 0) {
                paymentService.processRefund(bookingId, refundAmount, "Auto-refund from booking.cancelled Kafka event");
                log.info("Processed refund of {} for booking {} via Kafka", refundAmount, bookingId);
            }
        } catch (Exception ex) {
            log.error("Failed processing booking.cancelled event: {}", ex.getMessage());
        }
    }
}
