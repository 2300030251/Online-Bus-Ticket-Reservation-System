package com.busconnect.user.kafka;

import com.busconnect.user.service.UserProfileService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class UserEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(UserEventConsumer.class);

    private final UserProfileService userProfileService;
    private final ObjectMapper objectMapper;

    public UserEventConsumer(UserProfileService userProfileService, ObjectMapper objectMapper) {
        this.userProfileService = userProfileService;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "user.registered", groupId = "user-service-group")
    public void onUserRegistered(String message) {
        try {
            Map<String, Object> data = objectMapper.readValue(message, new TypeReference<>() {});
            Long authUserId = data.get("authUserId") != null ? ((Number) data.get("authUserId")).longValue() : null;
            String fullName = (String) data.get("fullName");
            String email = (String) data.get("email");
            String phone = (String) data.get("phone");
            String role = (String) data.get("role");
            if (email != null) {
                userProfileService.upsertFromAuthEvent(authUserId, fullName, email, phone, role);
                log.info("Synced user profile from Kafka user.registered event for {}", email);
            }
        } catch (Exception ex) {
            log.error("Failed to process user.registered event: {}", ex.getMessage());
        }
    }
}
