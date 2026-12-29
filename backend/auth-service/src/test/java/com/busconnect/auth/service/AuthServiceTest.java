package com.busconnect.auth.service;

import com.busconnect.auth.dto.AuthDtos.*;
import com.busconnect.auth.entity.RefreshToken;
import com.busconnect.auth.entity.Role;
import com.busconnect.auth.entity.UserAccount;
import com.busconnect.auth.kafka.AuthEventPublisher;
import com.busconnect.auth.repository.RefreshTokenRepository;
import com.busconnect.auth.repository.UserAccountRepository;
import com.busconnect.auth.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserAccountRepository userRepo;
    @Mock
    private RefreshTokenRepository refreshTokenRepo;
    @Mock
    private AuthEventPublisher eventPublisher;

    private AuthService authService;
    private PasswordEncoder encoder;

    @BeforeEach
    void setUp() {
        encoder = new BCryptPasswordEncoder();
        JwtService jwtService = new JwtService(
                "BusConnectUnitTestSecretKeyWithMoreThan32Chars1234567890",
                3600000L,
                86400000L
        );
        authService = new AuthService(userRepo, refreshTokenRepo, encoder, jwtService, eventPublisher);
    }

    @Test
    void registerCreatesPassengerAndPreventsAdminEscalation() {
        when(userRepo.existsByEmailIgnoreCase("alice@example.com")).thenReturn(false);
        when(userRepo.save(any(UserAccount.class))).thenAnswer(inv -> {
            UserAccount u = inv.getArgument(0);
            u.setId(10L);
            return u;
        });
        when(refreshTokenRepo.save(any(RefreshToken.class))).thenAnswer(inv -> inv.getArgument(0));

        AuthResponse response = authService.register(
                new RegisterRequest("Alice", "Alice@Example.com", "9999999999", "Secret@1", "ADMIN")
        );

        assertEquals(Role.PASSENGER, response.user().role());
        assertEquals("alice@example.com", response.user().email());
        assertNotNull(response.accessToken());
        verify(eventPublisher).publishUserRegistered(any(UserAccount.class));
    }

    @Test
    void registerRejectsDuplicateEmail() {
        when(userRepo.existsByEmailIgnoreCase("dup@example.com")).thenReturn(true);
        assertThrows(IllegalArgumentException.class, () ->
                authService.register(new RegisterRequest("Dup", "dup@example.com", "9999999999", "Secret@1", "PASSENGER"))
        );
    }

    @Test
    void loginFailsOnWrongPassword() {
        UserAccount user = new UserAccount();
        user.setId(1L);
        user.setEmail("test@example.com");
        user.setPasswordHash(encoder.encode("Correct@123"));
        user.setRole(Role.PASSENGER);
        user.setActive(true);

        when(userRepo.findByEmailIgnoreCase("test@example.com")).thenReturn(Optional.of(user));
        assertThrows(SecurityException.class, () ->
                authService.login(new LoginRequest("test@example.com", "Wrong@123"))
        );
    }
}
