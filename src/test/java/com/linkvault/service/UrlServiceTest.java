package com.linkvault.service;

import com.linkvault.dto.CreateUrlRequest;
import com.linkvault.dto.UrlResponse;
import com.linkvault.entity.UrlEntity;
import com.linkvault.enums.UrlStatus;
import com.linkvault.repository.UrlRepository;
import com.linkvault.util.Base62Encoder;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.lang.reflect.Proxy;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.UnaryOperator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UrlServiceTest {

    private static UrlRepository stubRepository(UnaryOperator<UrlEntity> onSave, AtomicInteger saveCalls) {
        return (UrlRepository) Proxy.newProxyInstance(
                UrlRepository.class.getClassLoader(),
                new Class<?>[]{UrlRepository.class},
                (proxy, method, args) -> {
                    if ("save".equals(method.getName()) && args != null && args.length == 1) {
                        saveCalls.incrementAndGet();
                        return onSave.apply((UrlEntity) args[0]);
                    }
                    throw new UnsupportedOperationException("Unexpected method: " + method.getName());
                }
        );
    }

    @Test
    void createShortUrlEncodesDatabaseGeneratedIdWithBase62() {
        CreateUrlRequest request = new CreateUrlRequest();
        request.setOriginalUrl("https://www.google.com");

        AtomicInteger saveCalls = new AtomicInteger();
        UrlRepository urlRepository = stubRepository(entity -> {
            if (saveCalls.get() == 1) {
                assertNull(entity.getShortCode());
                assertNull(entity.getShortUrl());
                ReflectionTestUtils.setField(entity, "id", 7L);
            } else {
                assertEquals("xPWQf", entity.getShortCode());
                assertEquals("http://localhost:8080/xPWQf", entity.getShortUrl());
            }
            return entity;
        }, saveCalls);

        UrlService urlService = new UrlService(urlRepository);
        UrlResponse response = urlService.createShortUrl(request);

        assertEquals(2, saveCalls.get());
        assertEquals(7L, response.getId());
        assertEquals("https://www.google.com", response.getOriginalUrl());
        assertEquals(5, response.getShortCode().length());
        assertEquals("xPWQf", response.getShortCode());
        assertEquals(500_000_007L, Base62Encoder.decode(response.getShortCode()));
        assertEquals("http://localhost:8080/xPWQf", response.getShortUrl());
        assertTrue(response.getActive());
        assertEquals(UrlStatus.ACTIVE, response.getStatus());
        assertEquals(0L, response.getClickCount());
        assertNotNull(response.getCreatedAt());
        assertNotNull(response.getUpdatedAt());
    }

    @Test
    void createShortUrlThrowsWhenDatabaseIdIsMissing() {
        CreateUrlRequest request = new CreateUrlRequest();
        request.setOriginalUrl("https://example.com/missing-id");

        AtomicInteger saveCalls = new AtomicInteger();
        UrlRepository urlRepository = stubRepository(entity -> entity, saveCalls);
        UrlService urlService = new UrlService(urlRepository);

        assertThrows(IllegalStateException.class, () -> urlService.createShortUrl(request));
        assertEquals(1, saveCalls.get());
    }
}
