package com.linkvault.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.linkvault.controller.UrlController;
import com.linkvault.entity.UrlEntity;
import com.linkvault.repository.UrlRepository;
import com.linkvault.service.UrlService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.lang.reflect.Proxy;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class JwtAuthenticationFilterTest {

    private static final String SECRET = "test-secret-key-that-is-at-least-32-bytes";

    private JwtService jwtService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        ObjectMapper objectMapper = new ObjectMapper();
        jwtService = new JwtService(SECRET, 3_600_000L, objectMapper);
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(jwtService, objectMapper);

        UrlRepository urlRepository = (UrlRepository) Proxy.newProxyInstance(
                UrlRepository.class.getClassLoader(),
                new Class<?>[]{UrlRepository.class},
                (proxy, method, args) -> {
                    if ("save".equals(method.getName()) && args != null && args.length == 1) {
                        UrlEntity entity = (UrlEntity) args[0];
                        if (entity.getId() == null) {
                            ReflectionTestUtils.setField(entity, "id", 7L);
                        }
                        return entity;
                    }
                    throw new UnsupportedOperationException("Unexpected method: " + method.getName());
                }
        );

        UrlController controller = new UrlController(new UrlService(urlRepository));
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .addFilters(filter)
                .build();
    }

    @Test
    void createUrlRejectsMissingBearerToken() throws Exception {
        mockMvc.perform(post("/api/v1/urls")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"originalUrl\":\"https://www.google.com\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Unauthorized"));
    }

    @Test
    void createUrlRejectsInvalidBearerToken() throws Exception {
        mockMvc.perform(post("/api/v1/urls")
                        .header("Authorization", "Bearer invalid.jwt.token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"originalUrl\":\"https://www.google.com\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Unauthorized"));
    }

    @Test
    void createUrlSucceedsWithValidBearerToken() throws Exception {
        String token = jwtService.generateToken(7L, "alice@example.com");

        mockMvc.perform(post("/api/v1/urls")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"originalUrl\":\"https://www.google.com\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.shortCode").value("xPWQf"))
                .andExpect(request().attribute(JwtAuthenticationFilter.ATTR_USER_ID, 7L))
                .andExpect(request().attribute(JwtAuthenticationFilter.ATTR_USER_EMAIL, "alice@example.com"));
    }
}
