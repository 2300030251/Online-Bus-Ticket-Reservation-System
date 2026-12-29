package com.busconnect.payment.kafka;

import com.busconnect.payment.entity.Payment;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class PaymentEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(PaymentEventPublisher.class);

    public static final String TOPIC_COMPLETED = "payment.completed";
    public static final String TOPIC_FAILED = "payment.failed";
    public static final String TOPIC_REFUNDED = "refund.processed";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public PaymentEventPublisher(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void publishCompleted(Payment p) { publish(TOPIC_COMPLETED, p, "PAYMENT_COMPLETED"); }
    public void publishFailed(Payment p) { publish(TOPIC_FAILED, p, "PAYMENT_FAILED"); }
    public void publishRefunded(Payment p) { publish(TOPIC_REFUNDED, p, "REFUND_PROCESSED"); }

    private void publish(String topic, Payment p, String eventType) {
        try {
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("eventType", eventType);
            payload.put("paymentId", p.getId());
            payload.put("bookingId", p.getBookingId());
            payload.put("pnr", p.getPnr());
            payload.put("userEmail", p.getUserEmail());
            payload.put("transactionRef", p.getTransactionRef());
            payload.put("amount", p.getAmount());
            payload.put("refundAmount", p.getRefundAmount());
            payload.put("refundRef", p.getRefundRef());
            payload.put("paymentMethod", p.getPaymentMethod());
            payload.put("status", p.getStatus());
            payload.put("timestamp", Instant.now().toString());
            String json = objectMapper.writeValueAsString(payload);
            kafkaTemplate.send(topic, p.getPnr(), json)
                    .whenComplete((r, ex) -> {
                        if (ex != null) {
                            log.warn("Kafka publish failed on {} for PNR {}: {}", topic, p.getPnr(), ex.getMessage());
                        } else {
                            log.info("Published {} for PNR {}", topic, p.getPnr());
                        }
                    });
        } catch (Exception ex) {
            log.warn("Unable to publish {} for PNR {}: {}", topic, p.getPnr(), ex.getMessage());
        }
    }
}
