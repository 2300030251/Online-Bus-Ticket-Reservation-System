package com.busconnect.notification.repository;

import com.busconnect.notification.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByUserEmailIgnoreCaseOrderByCreatedAtDesc(String userEmail);
    long countByUserEmailIgnoreCaseAndReadFalse(String userEmail);
    List<Notification> findAllByOrderByCreatedAtDesc();
}
