package com.busconnect.notification.controller;

import com.busconnect.notification.entity.Notification;
import com.busconnect.notification.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@Tag(name = "Notifications", description = "Kafka-driven In-App / Email / SMS Notification Log")
public class NotificationController {

    private final NotificationService service;

    public NotificationController(NotificationService service) {
        this.service = service;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("service", "notification-service", "status", "UP");
    }

    @GetMapping("/my")
    @Operation(summary = "List notifications for current user")
    public List<Notification> myNotifications(Authentication auth) {
        return service.getMyNotifications(auth.getName());
    }

    @GetMapping("/my/unread-count")
    public Map<String, Long> unreadCount(Authentication auth) {
        return Map.of("unreadCount", service.getUnreadCount(auth.getName()));
    }

    @PatchMapping("/{id}/read")
    public Notification markRead(@PathVariable Long id, Authentication auth) {
        return service.markRead(id, auth.getName());
    }

    @PatchMapping("/my/read-all")
    public Map<String, String> markAllRead(Authentication auth) {
        service.markAllRead(auth.getName());
        return Map.of("message", "All notifications marked as read");
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<Notification> listAll() {
        return service.listAll();
    }
}
