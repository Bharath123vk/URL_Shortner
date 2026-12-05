package com.linkvault.dto;

import java.time.LocalDateTime;
import com.linkvault.enums.UrlStatus;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Shortened URL details")
public class UrlResponse {

    @Schema(description = "Database record ID", example = "7")
    private Long id;

    @Schema(description = "Original target URL", example = "https://www.google.com")
    private String originalUrl;

    @Schema(description = "Base62-encoded short code", example = "xPWQf")
    private String shortCode;

    @Schema(description = "Full shortened URL", example = "http://localhost:8080/xPWQf")
    private String shortUrl;

    @Schema(description = "Whether the short URL is active", example = "true")
    private Boolean active;

    @Schema(description = "Operational status", example = "ACTIVE")
    private UrlStatus status;

    @Schema(description = "Total redirect count", example = "0")
    private Long clickCount;

    @Schema(description = "Creation timestamp")
    private LocalDateTime createdAt;

    @Schema(description = "Last update timestamp")
    private LocalDateTime updatedAt;

    @Schema(description = "Optional expiration timestamp")
    private LocalDateTime expiresAt;

    @Schema(description = "Optional last access timestamp")
    private LocalDateTime lastAccessedAt;

    // Constructor
    public UrlResponse(
            Long id,
            String originalUrl,
            String shortCode,
            String shortUrl,
            Boolean active,
            UrlStatus status,
            Long clickCount,
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            LocalDateTime expiresAt,
            LocalDateTime lastAccessedAt
    ) {
        this.id = id;
        this.originalUrl = originalUrl;
        this.shortCode = shortCode;
        this.shortUrl = shortUrl;
        this.active = active;
        this.status = status;
        this.clickCount = clickCount;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.expiresAt = expiresAt;
        this.lastAccessedAt = lastAccessedAt;
    }

    // Getter methods
    public Long getId() {
        return id;
    }

    public String getOriginalUrl() {
        return originalUrl;
    }

    public String getShortCode() {
        return shortCode;
    }

    public String getShortUrl() {
        return shortUrl;
    }

    public Boolean getActive() {
        return active;
    }

    public UrlStatus getStatus() {
        return status;
    }

    public Long getClickCount() {
        return clickCount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public LocalDateTime getLastAccessedAt() {
        return lastAccessedAt;
    }
}