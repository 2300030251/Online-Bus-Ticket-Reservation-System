package com.busconnect.auth.kafka;

import com.busconnect.auth.entity.UserAccount;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class AuthEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(AuthEventPublisher.class);
    public static final String TOPIC_USER_REGISTERED = "user.registered";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public AuthEventPublisher(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void publishUserRegistered(UserAccount user) {
        try {
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("authUserId", user.getId());
            payload.put("fullName", user.getFullName());
            payload.put("email", user.getEmail());
            payload.put("phone", user.getPhone());
            payload.put("role", user.getRole().name());
            payload.put("timestamp", Instant.now().toString());
            String json = objectMapper.writeValueAsString(payload);
            kafkaTemplate.send(TOPIC_USER_REGISTERED, user.getEmail(), json)
                    .whenComplete((res, ex) -> {
                        if (ex != null) {
                            log.warn("Kafka publish failed for user.registered ({}): {}", user.getEmail(), ex.getMessage());
                        } else {
                            log.info("Published user.registered event for {}", user.getEmail());
                        }
                    });
        } catch (Exception ex) {
            log.warn("Unable to publish user.registered event for {}: {}", user.getEmail(), ex.getMessage());
        }
    }
}
