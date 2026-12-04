package com.linkvault.dto;

import java.time.LocalDateTime;

public class AuthResponse {

    private Long id;
    private String email;
    private String message;
    private String token;
    private String tokenType;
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
