package com.linkvault.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Authentication response containing user info and JWT Bearer token")
public class AuthResponse {

    @Schema(description = "Database user ID", example = "1")
    private Long id;

    @Schema(description = "Normalized user email", example = "alice@example.com")
    private String email;

    @Schema(description = "Operation status message", example = "Sign in successful")
    private String message;

    @Schema(description = "Signed HS256 JWT token")
    private String token;

    @Schema(description = "Authorization token type", example = "Bearer")
    private String tokenType;

    @Schema(description = "Account creation timestamp")
    private LocalDateTime createdAt;

    public AuthResponse(Long id, String email, String message, String token, LocalDateTime createdAt) {
        this.id = id;
        this.email = email;
        this.message = message;
        this.token = token;
        this.tokenType = "Bearer";
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getMessage() {
        return message;
    }

    public String getToken() {
        return token;
    }

    public String getTokenType() {
        return tokenType;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
