package com.busconnect.notification.service;

import com.busconnect.notification.entity.Notification;
import com.busconnect.notification.repository.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);
    private final NotificationRepository repo;

    public NotificationService(NotificationRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public Notification create(String userEmail, String pnr, String eventType, String channel, String title, String message) {
        Notification n = new Notification();
        n.setUserEmail(userEmail.toLowerCase());
        n.setPnr(pnr);
        n.setEventType(eventType);
        n.setChannel(channel != null ? channel : "IN_APP");
        n.setTitle(title);
        n.setMessage(message);
        n.setRead(false);
        Notification saved = repo.save(n);
        log.info("[SIMULATED {} DISPATCH] To={} | Event={} | Title={}", saved.getChannel(), saved.getUserEmail(), eventType, title);
        return saved;
    }

    @Transactional(readOnly = true)
    public List<Notification> getMyNotifications(String email) {
        return repo.findByUserEmailIgnoreCaseOrderByCreatedAtDesc(email);
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(String email) {
        return repo.countByUserEmailIgnoreCaseAndReadFalse(email);
    }

    @Transactional
    public Notification markRead(Long id, String email) {
        Notification n = repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Notification not found"));
        if (!n.getUserEmail().equalsIgnoreCase(email)) {
            throw new SecurityException("Cannot modify another user's notification");
        }
        n.setRead(true);
        return repo.save(n);
    }

    @Transactional
    public void markAllRead(String email) {
        List<Notification> list = repo.findByUserEmailIgnoreCaseOrderByCreatedAtDesc(email);
        for (Notification n : list) {
            if (!n.isRead()) {
                n.setRead(true);
            }
        }
        repo.saveAll(list);
    }

    @Transactional(readOnly = true)
    public List<Notification> listAll() {
        return repo.findAllByOrderByCreatedAtDesc();
    }
}
