package com.linkvault.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.URL;

@Schema(description = "Request payload to shorten a URL")
public class CreateUrlRequest {

    @Schema(description = "Original target URL to shorten", example = "https://www.google.com")
    @NotBlank(message = "URL cannot be empty")
    @URL(message = "Enter a valid URL")
    private String originalUrl;

    public String getOriginalUrl() {
        return originalUrl;
    }

    public void setOriginalUrl(String originalUrl) {
        this.originalUrl = originalUrl;
    }
}