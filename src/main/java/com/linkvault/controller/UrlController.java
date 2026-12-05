package com.linkvault.controller;

import com.linkvault.dto.CreateUrlRequest;
import com.linkvault.dto.UrlResponse;
import com.linkvault.service.UrlService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/urls")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "URLs", description = "Protected endpoints for creating shortened URLs")
public class UrlController {

    private final UrlService urlService;

    public UrlController(UrlService urlService) {
        this.urlService = urlService;
    }

    @Operation(
            summary = "Create a shortened URL",
            description = "Stores the original URL in PostgreSQL and Base62-encodes the generated ID into a short code. Requires a valid JWT Bearer token."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Short URL created successfully",
                    content = @Content(schema = @Schema(implementation = UrlResponse.class))
            ),
            @ApiResponse(responseCode = "400", description = "Invalid or blank URL", content = @Content),
            @ApiResponse(responseCode = "401", description = "Missing, invalid, or expired JWT token", content = @Content)
    })
    @PostMapping
    public ResponseEntity<UrlResponse> createShortUrl(
            @Valid @RequestBody CreateUrlRequest request) {

        UrlResponse created = urlService.createShortUrl(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(created);
    }
}