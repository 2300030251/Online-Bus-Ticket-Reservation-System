package com.busconnect.booking.kafka;

import com.busconnect.booking.entity.Booking;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class BookingEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(BookingEventPublisher.class);

    public static final String TOPIC_CREATED = "booking.created";
    public static final String TOPIC_CONFIRMED = "booking.confirmed";
    public static final String TOPIC_CANCELLED = "booking.cancelled";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public BookingEventPublisher(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void publishBookingCreated(Booking booking) {
        publish(TOPIC_CREATED, booking, "BOOKING_CREATED");
    }

    public void publishBookingConfirmed(Booking booking) {
        publish(TOPIC_CONFIRMED, booking, "BOOKING_CONFIRMED");
    }

    public void publishBookingCancelled(Booking booking) {
        publish(TOPIC_CANCELLED, booking, "BOOKING_CANCELLED");
    }

    private void publish(String topic, Booking booking, String eventType) {
        try {
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("eventType", eventType);
            payload.put("bookingId", booking.getId());
            payload.put("pnr", booking.getPnr());
            payload.put("userId", booking.getUserId());
            payload.put("userEmail", booking.getUserEmail());
            payload.put("scheduleId", booking.getScheduleId());
            payload.put("busName", booking.getBusName());
            payload.put("sourceCity", booking.getSourceCity());
            payload.put("destinationCity", booking.getDestinationCity());
            payload.put("travelDate", booking.getTravelDate() != null ? booking.getTravelDate().toString() : null);
            payload.put("departureTime", booking.getDepartureTime() != null ? booking.getDepartureTime().toString() : null);
            payload.put("seatNumbers", booking.getSeatNumbers());
            payload.put("totalAmount", booking.getTotalAmount());
            payload.put("refundAmount", booking.getRefundAmount());
            payload.put("status", booking.getStatus());
            payload.put("cancellationReason", booking.getCancellationReason());
            payload.put("timestamp", Instant.now().toString());
            String json = objectMapper.writeValueAsString(payload);
            kafkaTemplate.send(topic, booking.getPnr(), json)
                    .whenComplete((r, ex) -> {
                        if (ex != null) {
                            log.warn("Kafka publish failed on {} for PNR {}: {}", topic, booking.getPnr(), ex.getMessage());
                        } else {
                            log.info("Published {} event for PNR {}", topic, booking.getPnr());
                        }
                    });
        } catch (Exception ex) {
            log.warn("Unable to serialize/publish {} for PNR {}: {}", topic, booking.getPnr(), ex.getMessage());
        }
    }
}
