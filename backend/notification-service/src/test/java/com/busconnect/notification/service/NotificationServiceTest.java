package com.busconnect.notification.service;

import com.busconnect.notification.entity.Notification;
import com.busconnect.notification.repository.NotificationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock private NotificationRepository repo;
    @InjectMocks private NotificationService service;

    @Test
    void createPersistsUnreadNotification() {
        when(repo.save(any(Notification.class))).thenAnswer(inv -> inv.getArgument(0));
        Notification n = service.create("a@b.com", "BC123", "BOOKING_CONFIRMED", "EMAIL", "Confirmed", "Body");
        assertFalse(n.isRead());
        assertEquals("a@b.com", n.getUserEmail());
    }

    @Test
    void markReadPreventsModifyingOtherUserNotification() {
        Notification n = new Notification();
        n.setId(5L);
        n.setUserEmail("owner@b.com");
        when(repo.findById(5L)).thenReturn(Optional.of(n));
        assertThrows(SecurityException.class, () -> service.markRead(5L, "other@b.com"));
    }
}
