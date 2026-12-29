package com.busconnect.gateway;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import com.busconnect.gateway.filter.JwtAuthenticationGlobalFilter;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

class JwtAuthenticationGlobalFilterTest {

    private static final String SECRET = "BusConnectTestSecretKeyMustBeAtLeast32CharactersLong12345";

    @Test
    void publicSearchEndpointAllowsAnonymousAccess() {
        JwtAuthenticationGlobalFilter filter = new JwtAuthenticationGlobalFilter(SECRET);
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/schedules/search?source=Hyderabad&destination=Bengaluru").build()
        );
        AtomicBoolean invoked = new AtomicBoolean(false);
        GatewayFilterChain chain = ex -> {
            invoked.set(true);
            return Mono.empty();
        };

        filter.filter(exchange, chain).block();
        assertTrue(invoked.get());
    }

    @Test
    void protectedEndpointRejectsMissingToken() {
        JwtAuthenticationGlobalFilter filter = new JwtAuthenticationGlobalFilter(SECRET);
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.post("/api/bookings").build()
        );
        AtomicBoolean invoked = new AtomicBoolean(false);
        GatewayFilterChain chain = ex -> {
            invoked.set(true);
            return Mono.empty();
        };

        filter.filter(exchange, chain).block();
        assertFalse(invoked.get());
        assertEquals(HttpStatus.UNAUTHORIZED, exchange.getResponse().getStatusCode());
    }

    @Test
    void protectedEndpointAcceptsValidJwtAndForwardsHeaders() {
        SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
        String token = Jwts.builder()
                .subject("passenger@busconnect.local")
                .claim("userId", 3L)
                .claim("role", "PASSENGER")
                .claim("type", "ACCESS")
                .issuedAt(new Date())
                .expiration(Date.from(Instant.now().plusSeconds(3600)))
                .signWith(key)
                .compact();

        JwtAuthenticationGlobalFilter filter = new JwtAuthenticationGlobalFilter(SECRET);
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/bookings/my")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .build()
        );

        AtomicBoolean invoked = new AtomicBoolean(false);
        GatewayFilterChain chain = ex -> {
            invoked.set(true);
            assertEquals("3", ex.getRequest().getHeaders().getFirst("X-User-Id"));
            assertEquals("passenger@busconnect.local", ex.getRequest().getHeaders().getFirst("X-User-Email"));
            assertEquals("PASSENGER", ex.getRequest().getHeaders().getFirst("X-User-Role"));
            return Mono.empty();
        };

        filter.filter(exchange, chain).block();
        assertTrue(invoked.get());
    }
}
