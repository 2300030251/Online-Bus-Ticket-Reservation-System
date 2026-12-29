package com.busconnect.auth.config;

import com.busconnect.auth.entity.Role;
import com.busconnect.auth.entity.UserAccount;
import com.busconnect.auth.kafka.AuthEventPublisher;
import com.busconnect.auth.repository.UserAccountRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AuthDataSeeder {

    private static final Logger log = LoggerFactory.getLogger(AuthDataSeeder.class);

    private final UserAccountRepository userRepo;
    private final PasswordEncoder passwordEncoder;
    private final AuthEventPublisher eventPublisher;

    public AuthDataSeeder(UserAccountRepository userRepo, PasswordEncoder passwordEncoder, AuthEventPublisher eventPublisher) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
        this.eventPublisher = eventPublisher;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void seedDefaultAccounts() {
        seedIfMissing("BusConnect Admin", "admin@busconnect.local", "9876543201", "Admin@123", Role.ADMIN);
        seedIfMissing("Deccan Travels Operator", "operator@busconnect.local", "9876543202", "Operator@123", Role.OPERATOR);
        seedIfMissing("Priya Sharma", "passenger@busconnect.local", "9876543203", "Passenger@123", Role.PASSENGER);
    }

    private void seedIfMissing(String name, String email, String phone, String rawPassword, Role role) {
        if (userRepo.existsByEmailIgnoreCase(email)) {
            return;
        }
        UserAccount user = new UserAccount();
        user.setFullName(name);
        user.setEmail(email);
        user.setPhone(phone);
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        user.setRole(role);
        user.setActive(true);
        UserAccount saved = userRepo.save(user);
        log.info("Seeded default {} account: {}", role, email);
        eventPublisher.publishUserRegistered(saved);
    }
}
