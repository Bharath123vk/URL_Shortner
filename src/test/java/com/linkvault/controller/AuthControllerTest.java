package com.linkvault.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.linkvault.entity.UserEntity;
import com.linkvault.repository.UserRepository;
import com.linkvault.security.JwtAuthenticationFilter;
import com.linkvault.security.JwtService;
import com.linkvault.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthControllerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        Map<String, UserEntity> store = new HashMap<>();
        AtomicLong sequence = new AtomicLong(1L);
        UserRepository repository = (UserRepository) Proxy.newProxyInstance(
                UserRepository.class.getClassLoader(),
                new Class<?>[]{UserRepository.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "existsByEmail":
                            return store.containsKey((String) args[0]);
                        case "findByEmail":
                            return Optional.ofNullable(store.get((String) args[0]));
                        case "save":
                            UserEntity user = (UserEntity) args[0];
                            if (user.getId() == null) {
                                ReflectionTestUtils.setField(user, "id", sequence.getAndIncrement());
                            }
                            store.put(user.getEmail(), user);
                            return user;
                        default:
                            throw new UnsupportedOperationException("Unexpected method: " + method.getName());
                    }
                }
        );

        ObjectMapper objectMapper = new ObjectMapper();
        JwtService jwtService = new JwtService(
                "test-secret-key-that-is-at-least-32-bytes", 3_600_000L, objectMapper);
        AuthController controller = new AuthController(new AuthService(repository, jwtService));
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .addFilters(new JwtAuthenticationFilter(jwtService, objectMapper))
                .build();
    }

    @Test
    void signUpAndSignInEndpointsWorkEndToEnd() throws Exception {
        String body = """
                {
                  "email": "alice@example.com",
                  "password": "Password123"
                }
                """;

        mockMvc.perform(post("/api/v1/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("alice@example.com"))
                .andExpect(jsonPath("$.message").value("User registered successfully"))
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.password").doesNotExist());

        mockMvc.perform(post("/api/v1/auth/signin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("alice@example.com"))
                .andExpect(jsonPath("$.message").value("Sign in successful"))
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void signUpRejectsInvalidEmail() throws Exception {
        String body = """
                {
                  "email": "not-an-email",
                  "password": "Password123"
                }
                """;

        mockMvc.perform(post("/api/v1/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }
}
