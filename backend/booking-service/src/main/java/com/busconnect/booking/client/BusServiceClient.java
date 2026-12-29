package com.busconnect.booking.client;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import javax.crypto.SecretKey;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Component
public class BusServiceClient {

    private final RestClient restClient;
    private final SecretKey secretKey;

    public BusServiceClient(
            @Value("${bus.service.url:http://localhost:8083}") String busServiceUrl,
            @Value("${jwt.secret}") String jwtSecret
    ) {
        this.restClient = RestClient.builder().baseUrl(busServiceUrl).build();
        this.secretKey = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> getSchedule(Long scheduleId) {
        return restClient.get()
                .uri("/api/schedules/{id}", scheduleId)
                .retrieve()
                .body(Map.class);
    }

    @SuppressWarnings("unchecked")
    public BigDecimal lockSeats(Long scheduleId, List<String> seatNumbers, String pnr, String authHeader) {
        Map<String, Object> res = restClient.post()
                .uri("/api/schedules/{id}/seats/lock", scheduleId)
                .header(HttpHeaders.AUTHORIZATION, resolveToken(authHeader))
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("seatNumbers", seatNumbers, "pnr", pnr))
                .retrieve()
                .body(Map.class);
        Object fare = res != null ? res.get("totalFare") : null;
        return fare != null ? new BigDecimal(String.valueOf(fare)) : BigDecimal.ZERO;
    }

    public void confirmSeats(Long scheduleId, List<String> seatNumbers, String pnr) {
        restClient.post()
                .uri("/api/schedules/{id}/seats/confirm", scheduleId)
                .header(HttpHeaders.AUTHORIZATION, createServiceToken())
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("seatNumbers", seatNumbers, "pnr", pnr))
                .retrieve()
                .toBodilessEntity();
    }

    public void releaseSeats(Long scheduleId, List<String> seatNumbers, String pnr) {
        restClient.post()
                .uri("/api/schedules/{id}/seats/release", scheduleId)
                .header(HttpHeaders.AUTHORIZATION, createServiceToken())
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("seatNumbers", seatNumbers, "pnr", pnr))
                .retrieve()
                .toBodilessEntity();
    }

    private String resolveToken(String incomingHeader) {
        if (incomingHeader != null && incomingHeader.startsWith("Bearer ")) {
            return incomingHeader;
        }
        return createServiceToken();
    }

    private String createServiceToken() {
        Instant now = Instant.now();
        String jwt = Jwts.builder()
                .subject("booking-service@busconnect.local")
                .claim("role", "ADMIN")
                .claim("type", "ACCESS")
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(300)))
                .signWith(secretKey)
                .compact();
        return "Bearer " + jwt;
    }
}
