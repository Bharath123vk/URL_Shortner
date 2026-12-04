package com.linkvault.security;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Clock;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Generates and validates RFC 7519 HS256 JWT tokens using JDK HMAC-SHA256.
 */
@Service
public class JwtService {

    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final int MIN_SECRET_BYTES = 32;
    private static final Base64.Encoder URL_ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder URL_DECODER = Base64.getUrlDecoder();
    private static final TypeReference<Map<String, Object>> MAP_TYPE = new TypeReference<>() {
    };

    private final byte[] secretBytes;
    private final long expirationMs;
    private final ObjectMapper objectMapper;
    private final Clock clock;

    @Autowired
    public JwtService(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.expiration-ms:86400000}") long expirationMs,
            ObjectMapper objectMapper
    ) {
        this(secret, expirationMs, objectMapper, Clock.systemUTC());
    }

    public JwtService(String secret, long expirationMs, ObjectMapper objectMapper, Clock clock) {
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < MIN_SECRET_BYTES) {
            throw new IllegalArgumentException("JWT secret must be at least 32 bytes long");
        }
        if (expirationMs <= 0) {
            throw new IllegalArgumentException("JWT expirationMs must be positive");
        }
        this.secretBytes = secret.getBytes(StandardCharsets.UTF_8);
        this.expirationMs = expirationMs;
        this.objectMapper = objectMapper;
        this.clock = clock;
    }

    /**
     * Generates a signed HS256 JWT token for the given user.
     */
    public String generateToken(Long userId, String email) {
        if (userId == null || email == null || email.isBlank()) {
            throw new IllegalArgumentException("User ID and email must not be null or blank");
        }

        Instant now = clock.instant();
        long issuedAtSec = now.getEpochSecond();
        long expiresAtSec = now.plusMillis(expirationMs).getEpochSecond();

        Map<String, Object> header = Map.of("alg", "HS256", "typ", "JWT");
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("sub", email);
        payload.put("userId", userId);
        payload.put("iat", issuedAtSec);
        payload.put("exp", expiresAtSec);

        String encodedHeader = encodeJson(header);
        String encodedPayload = encodeJson(payload);
        String signingInput = encodedHeader + "." + encodedPayload;
        String signature = URL_ENCODER.encodeToString(sign(signingInput));
        return signingInput + "." + signature;
    }

    /**
     * Verifies the token signature and expiration, returning the parsed claims.
     */
    public JwtClaims validateAndParse(String token) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("JWT token is missing");
        }

        String[] parts = token.split("\\.");
        if (parts.length != 3 || parts[0].isEmpty() || parts[1].isEmpty() || parts[2].isEmpty()) {
            throw new IllegalArgumentException("Malformed JWT token");
        }

        String signingInput = parts[0] + "." + parts[1];
        byte[] expectedSignature = sign(signingInput);
        byte[] actualSignature = decodeUrlBase64(parts[2]);

        if (!MessageDigest.isEqual(expectedSignature, actualSignature)) {
            throw new IllegalArgumentException("Invalid JWT signature");
        }

        Map<String, Object> header = decodeJson(parts[0]);
        if (!"HS256".equals(header.get("alg"))) {
            throw new IllegalArgumentException("Unsupported JWT algorithm");
        }

        Map<String, Object> payload = decodeJson(parts[1]);
        String subject = asString(payload.get("sub"), "sub");
        long userId = asLong(payload.get("userId"), "userId");
        long issuedAt = asLong(payload.get("iat"), "iat");
        long expiresAt = asLong(payload.get("exp"), "exp");

        long nowSec = clock.instant().getEpochSecond();
        if (expiresAt <= nowSec) {
            throw new IllegalArgumentException("JWT token has expired");
        }

        return new JwtClaims(userId, subject, issuedAt, expiresAt);
    }

    private String encodeJson(Map<String, Object> data) {
        try {
            byte[] jsonBytes = objectMapper.writeValueAsBytes(data);
            return URL_ENCODER.encodeToString(jsonBytes);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Failed to serialize JWT JSON", ex);
        }
    }

    private Map<String, Object> decodeJson(String encodedPart) {
        try {
            byte[] jsonBytes = decodeUrlBase64(encodedPart);
            return objectMapper.readValue(jsonBytes, MAP_TYPE);
        } catch (Exception ex) {
            throw new IllegalArgumentException("Malformed JWT JSON payload", ex);
        }
    }

    private static byte[] decodeUrlBase64(String encoded) {
        try {
            return URL_DECODER.decode(encoded);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Invalid Base64URL encoding in JWT", ex);
        }
    }

    private byte[] sign(String signingInput) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(new SecretKeySpec(secretBytes, HMAC_ALGORITHM));
            return mac.doFinal(signingInput.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException | InvalidKeyException ex) {
            throw new IllegalStateException("Failed to compute HMAC-SHA256 signature", ex);
        }
    }

    private static String asString(Object value, String field) {
        if (value instanceof String str && !str.isBlank()) {
            return str;
        }
        throw new IllegalArgumentException("Missing or invalid JWT claim: " + field);
    }

    private static long asLong(Object value, String field) {
        if (value instanceof Number num) {
            return num.longValue();
        }
        throw new IllegalArgumentException("Missing or invalid JWT claim: " + field);
    }

    public record JwtClaims(Long userId, String email, long issuedAt, long expiresAt) {
    }
}
