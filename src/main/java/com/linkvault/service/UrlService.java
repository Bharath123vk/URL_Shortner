package com.linkvault.service;

import com.linkvault.dto.CreateUrlRequest;
import com.linkvault.dto.UrlResponse;
import com.linkvault.entity.UrlEntity;
import com.linkvault.enums.UrlStatus;
import com.linkvault.repository.UrlRepository;
import com.linkvault.util.Base62Encoder;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class UrlService {

    private static final String BASE_URL = "http://localhost:8080/";
    // Offset in [62^4, 62^5) so small database IDs encode to 5-character Base62 short codes
    private static final long ID_OFFSET = 500_000_000L;

    private final UrlRepository urlRepository;

    public UrlService(UrlRepository urlRepository) {
        this.urlRepository = urlRepository;
    }

    @Transactional
    public UrlResponse createShortUrl(CreateUrlRequest request) {

        // Store original URL first with shortCode and shortUrl as null so the DB assigns the unique ID
        UrlEntity entity = new UrlEntity();

        entity.setOriginalUrl(request.getOriginalUrl());
        entity.setShortCode(null);
        entity.setShortUrl(null);

        entity.setActive(true);
        entity.setStatus(UrlStatus.ACTIVE);
        entity.setClickCount(0L);

        LocalDateTime now = LocalDateTime.now();

        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);

        entity.setExpiresAt(null);
        entity.setLastAccessedAt(null);

        // Save into PostgreSQL to obtain the generated ID, then encode it with Base62
        UrlEntity saved = urlRepository.save(entity);
        if (saved.getId() == null) {
            throw new IllegalStateException("Database ID was not generated when saving URL entity");
        }

        String shortCode = Base62Encoder.encode(saved.getId() + ID_OFFSET);
        saved.setShortCode(shortCode);
        saved.setShortUrl(BASE_URL + shortCode);
        saved = urlRepository.save(saved);

        // Convert Entity into Response DTO
        return new UrlResponse(
                saved.getId(),
                saved.getOriginalUrl(),
                saved.getShortCode(),
                saved.getShortUrl(),
                saved.getActive(),
                saved.getStatus(),
                saved.getClickCount(),
                saved.getCreatedAt(),
                saved.getUpdatedAt(),
                saved.getExpiresAt(),
                saved.getLastAccessedAt()
        );
    }
}