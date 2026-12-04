package com.linkvault.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtServiceTest {

    private static final String SECRET = "test-secret-key-that-is-at-least-32-bytes";

    @Test
    void generateAndValidateTokenRoundTripsClaims() {
        Instant fixedNow = Instant.parse("2026-12-04T10:00:00Z");
        Clock clock = Clock.fixed(fixedNow, ZoneOffset.UTC);
        JwtService jwtService = new JwtService(SECRET, 3_600_000L, new ObjectMapper(), clock);

        String token = jwtService.generateToken(42L, "alice@example.com");
        JwtService.JwtClaims claims = jwtService.validateAndParse(token);

        assertEquals(42L, claims.userId());
        assertEquals("alice@example.com", claims.email());
        assertEquals(fixedNow.getEpochSecond(), claims.issuedAt());
        assertEquals(fixedNow.plusSeconds(3600).getEpochSecond(), claims.expiresAt());
    }

    @Test
    void validateRejectsTamperedToken() {
        Clock clock = Clock.fixed(Instant.parse("2026-12-04T10:00:00Z"), ZoneOffset.UTC);
        JwtService jwtService = new JwtService(SECRET, 3_600_000L, new ObjectMapper(), clock);

        String token = jwtService.generateToken(1L, "alice@example.com");
        String tampered = token.substring(0, token.length() - 2) + "aa";

        assertThrows(IllegalArgumentException.class, () -> jwtService.validateAndParse(tampered));
    }

    @Test
    void validateRejectsExpiredToken() {
        Instant issuedAt = Instant.parse("2026-12-04T10:00:00Z");
        JwtService issuer = new JwtService(
                SECRET, 1_000L, new ObjectMapper(), Clock.fixed(issuedAt, ZoneOffset.UTC));
        String token = issuer.generateToken(1L, "alice@example.com");

        JwtService validatorLater = new JwtService(
                SECRET, 1_000L, new ObjectMapper(), Clock.fixed(issuedAt.plusSeconds(5), ZoneOffset.UTC));

        assertThrows(IllegalArgumentException.class, () -> validatorLater.validateAndParse(token));
    }

    @Test
    void constructorRejectsShortSecret() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new JwtService("too-short", 3_600_000L, new ObjectMapper(), Clock.systemUTC())
        );
    }
}
