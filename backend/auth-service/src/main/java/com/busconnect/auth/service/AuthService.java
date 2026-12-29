package com.busconnect.auth.service;

import com.busconnect.auth.dto.AuthDtos.*;
import com.busconnect.auth.entity.RefreshToken;
import com.busconnect.auth.entity.Role;
import com.busconnect.auth.entity.UserAccount;
import com.busconnect.auth.kafka.AuthEventPublisher;
import com.busconnect.auth.repository.RefreshTokenRepository;
import com.busconnect.auth.repository.UserAccountRepository;
import com.busconnect.auth.security.JwtService;
import io.jsonwebtoken.Claims;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class AuthService {

    private final UserAccountRepository userRepo;
    private final RefreshTokenRepository refreshTokenRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthEventPublisher eventPublisher;

    public AuthService(
            UserAccountRepository userRepo,
            RefreshTokenRepository refreshTokenRepo,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            AuthEventPublisher eventPublisher
    ) {
        this.userRepo = userRepo;
        this.refreshTokenRepo = refreshTokenRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        if (userRepo.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new IllegalArgumentException("An account with this email already exists");
        }

        Role role = resolveRegistrationRole(request.role());
        UserAccount user = new UserAccount();
        user.setFullName(request.fullName().trim());
        user.setEmail(normalizedEmail);
        user.setPhone(request.phone() != null ? request.phone().trim() : null);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(role);
        user.setActive(true);

        UserAccount saved = userRepo.save(user);
        eventPublisher.publishUserRegistered(saved);
        return issueTokens(saved);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        UserAccount user = userRepo.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new SecurityException("Invalid email or password"));

        if (!user.isActive()) {
            throw new SecurityException("Your account is deactivated. Please contact support.");
        }
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new SecurityException("Invalid email or password");
        }
        return issueTokens(user);
    }

    @Transactional
    public AuthResponse refresh(RefreshRequest request) {
        RefreshToken stored = refreshTokenRepo.findByToken(request.refreshToken())
                .orElseThrow(() -> new SecurityException("Invalid refresh token"));

        if (stored.isRevoked() || stored.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new SecurityException("Refresh token has expired or been revoked");
        }

        Claims claims = jwtService.parseClaims(request.refreshToken());
        if (!"REFRESH".equalsIgnoreCase(claims.get("type", String.class))) {
            throw new SecurityException("Invalid token type");
        }

        UserAccount user = stored.getUser();
        if (!user.isActive()) {
            throw new SecurityException("Account is deactivated");
        }

        stored.setRevoked(true);
        refreshTokenRepo.save(stored);
        return issueTokens(user);
    }

    @Transactional
    public void logout(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            return;
        }
        refreshTokenRepo.findByToken(refreshToken).ifPresent(token -> {
            token.setRevoked(true);
            refreshTokenRepo.save(token);
        });
    }

    @Transactional(readOnly = true)
    public UserSummary getCurrentUser(String email) {
        UserAccount user = userRepo.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return toSummary(user);
    }

    @Transactional
    public void changePassword(String email, ChangePasswordRequest request) {
        UserAccount user = userRepo.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepo.save(user);
    }

    @Transactional(readOnly = true)
    public List<UserSummary> listAllUsers() {
        return userRepo.findAll().stream().map(this::toSummary).toList();
    }

    @Transactional
    public UserSummary updateUserStatus(Long id, boolean active) {
        UserAccount user = userRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        user.setActive(active);
        return toSummary(userRepo.save(user));
    }

    private Role resolveRegistrationRole(String requested) {
        if (requested == null || requested.isBlank()) {
            return Role.PASSENGER;
        }
        if ("OPERATOR".equalsIgnoreCase(requested.trim())) {
            return Role.OPERATOR;
        }
        return Role.PASSENGER;
    }

    private AuthResponse issueTokens(UserAccount user) {
        String accessToken = jwtService.generateAccessToken(user);
        String refreshTokenValue = jwtService.generateRefreshToken(user);

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setToken(refreshTokenValue);
        refreshToken.setExpiresAt(LocalDateTime.now().plus(jwtService.getRefreshExpirationMs(), ChronoUnit.MILLIS));
        refreshToken.setRevoked(false);
        refreshTokenRepo.save(refreshToken);

        return new AuthResponse(
                accessToken,
                refreshTokenValue,
                "Bearer",
                jwtService.getAccessExpirationMs(),
                toSummary(user)
        );
    }

    private UserSummary toSummary(UserAccount user) {
        return new UserSummary(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getRole(),
                user.isActive(),
                user.getCreatedAt()
        );
    }
}
