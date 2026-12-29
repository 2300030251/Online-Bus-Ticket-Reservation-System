package com.busconnect.notification.kafka;

import com.busconnect.notification.service.NotificationService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class NotificationEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(NotificationEventConsumer.class);

    private final NotificationService service;
    private final ObjectMapper objectMapper;

    public NotificationEventConsumer(NotificationService service, ObjectMapper objectMapper) {
        this.service = service;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "user.registered", groupId = "notification-service-group")
    public void onUserRegistered(String message) {
        handle(message, data -> {
            String email = str(data, "email");
            String name = str(data, "fullName");
            service.create(email, null, "USER_REGISTERED", "EMAIL",
                    "Welcome to BusConnect!",
                    "Hi " + name + ", your BusConnect account is active. Book comfortable intercity buses anytime.");
        });
    }

    @KafkaListener(topics = "booking.created", groupId = "notification-service-group")
    public void onBookingCreated(String message) {
        handle(message, data -> service.create(
                str(data, "userEmail"), str(data, "pnr"), "BOOKING_CREATED", "IN_APP",
                "Seats Reserved — Complete Payment",
                "Seats " + str(data, "seatNumbers") + " on " + str(data, "sourceCity") + " → " + str(data, "destinationCity")
                        + " (PNR: " + str(data, "pnr") + ") are held for 15 minutes. Amount: ₹" + str(data, "totalAmount") + "."
        ));
    }

    @KafkaListener(topics = "booking.confirmed", groupId = "notification-service-group")
    public void onBookingConfirmed(String message) {
        handle(message, data -> service.create(
                str(data, "userEmail"), str(data, "pnr"), "BOOKING_CONFIRMED", "EMAIL",
                "Ticket Confirmed! PNR " + str(data, "pnr"),
                "Your trip from " + str(data, "sourceCity") + " to " + str(data, "destinationCity")
                        + " on " + str(data, "travelDate") + " at " + str(data, "departureTime")
                        + " is confirmed. Seats: " + str(data, "seatNumbers") + "."
        ));
    }

    @KafkaListener(topics = "booking.cancelled", groupId = "notification-service-group")
    public void onBookingCancelled(String message) {
        handle(message, data -> service.create(
                str(data, "userEmail"), str(data, "pnr"), "BOOKING_CANCELLED", "SMS",
                "Booking Cancelled — PNR " + str(data, "pnr"),
                "Your booking (" + str(data, "sourceCity") + " → " + str(data, "destinationCity")
                        + ") was cancelled. Estimated refund: ₹" + str(data, "refundAmount") + "."
        ));
    }

    @KafkaListener(topics = "payment.completed", groupId = "notification-service-group")
    public void onPaymentCompleted(String message) {
        handle(message, data -> service.create(
                str(data, "userEmail"), str(data, "pnr"), "PAYMENT_COMPLETED", "EMAIL",
                "Payment Successful (₹" + str(data, "amount") + ")",
                "Transaction " + str(data, "transactionRef") + " via " + str(data, "paymentMethod")
                        + " succeeded for PNR " + str(data, "pnr") + "."
        ));
    }

    @KafkaListener(topics = "payment.failed", groupId = "notification-service-group")
    public void onPaymentFailed(String message) {
        handle(message, data -> service.create(
                str(data, "userEmail"), str(data, "pnr"), "PAYMENT_FAILED", "IN_APP",
                "Payment Failed — PNR " + str(data, "pnr"),
                "Your payment attempt did not go through and held seats were released. Please try booking again."
        ));
    }

    @KafkaListener(topics = "refund.processed", groupId = "notification-service-group")
    public void onRefundProcessed(String message) {
        handle(message, data -> service.create(
                str(data, "userEmail"), str(data, "pnr"), "REFUND_PROCESSED", "EMAIL",
                "Refund Processed (₹" + str(data, "refundAmount") + ")",
                "Refund ref " + str(data, "refundRef") + " for PNR " + str(data, "pnr")
                        + " has been completed in our local ledger."
        ));
    }

    private void handle(String message, java.util.function.Consumer<Map<String, Object>> consumer) {
        try {
            Map<String, Object> data = objectMapper.readValue(message, new TypeReference<>() {});
            consumer.accept(data);
        } catch (Exception ex) {
            log.error("Failed to process Kafka notification event: {}", ex.getMessage());
        }
    }

    private String str(Map<String, Object> map, String key) {
        Object val = map.get(key);
        return val != null ? String.valueOf(val) : "";
    }
}
