package com.busconnect.booking.kafka;

import com.busconnect.booking.service.BookingService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;

@Component
public class BookingEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(BookingEventConsumer.class);

    private final BookingService bookingService;
    private final ObjectMapper objectMapper;

    public BookingEventConsumer(BookingService bookingService, ObjectMapper objectMapper) {
        this.bookingService = bookingService;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "payment.completed", groupId = "booking-service-group")
    public void onPaymentCompleted(String message) {
        try {
            Map<String, Object> data = objectMapper.readValue(message, new TypeReference<>() {});
            Long bookingId = ((Number) data.get("bookingId")).longValue();
            bookingService.confirmBooking(bookingId);
            log.info("Confirmed booking {} via Kafka payment.completed event", bookingId);
        } catch (Exception ex) {
            log.error("Failed processing payment.completed event: {}", ex.getMessage());
        }
    }

    @KafkaListener(topics = "payment.failed", groupId = "booking-service-group")
    public void onPaymentFailed(String message) {
        try {
            Map<String, Object> data = objectMapper.readValue(message, new TypeReference<>() {});
            Long bookingId = ((Number) data.get("bookingId")).longValue();
            bookingService.handlePaymentFailed(bookingId);
            log.info("Marked booking {} PAYMENT_FAILED via Kafka event", bookingId);
        } catch (Exception ex) {
            log.error("Failed processing payment.failed event: {}", ex.getMessage());
        }
    }

    @KafkaListener(topics = "refund.processed", groupId = "booking-service-group")
    public void onRefundProcessed(String message) {
        try {
            Map<String, Object> data = objectMapper.readValue(message, new TypeReference<>() {});
            Long bookingId = ((Number) data.get("bookingId")).longValue();
            BigDecimal refundAmount = data.get("refundAmount") != null
                    ? new BigDecimal(String.valueOf(data.get("refundAmount"))) : null;
            bookingService.handleRefundProcessed(bookingId, refundAmount);
            log.info("Updated refund status for booking {} via Kafka refund.processed event", bookingId);
        } catch (Exception ex) {
            log.error("Failed processing refund.processed event: {}", ex.getMessage());
        }
    }
}
