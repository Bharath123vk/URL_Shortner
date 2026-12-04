package com.linkvault.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.linkvault.dto.AuthRequest;
import com.linkvault.dto.AuthResponse;
import com.linkvault.entity.UserEntity;
import com.linkvault.repository.UserRepository;
import com.linkvault.security.JwtService;
import com.linkvault.util.PasswordHasher;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthServiceTest {

    private static final String TEST_JWT_SECRET = "test-secret-key-that-is-at-least-32-bytes";

    private static JwtService jwtService() {
        return new JwtService(TEST_JWT_SECRET, 3_600_000L, new ObjectMapper());
    }

    private static UserRepository inMemoryRepository(Map<String, UserEntity> store) {
        AtomicLong sequence = new AtomicLong(1L);
        return (UserRepository) Proxy.newProxyInstance(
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
    }

    @Test
    void signUpStoresNormalizedEmailAndHashedPassword() {
        Map<String, UserEntity> store = new HashMap<>();
        JwtService jwtService = jwtService();
        AuthService authService = new AuthService(inMemoryRepository(store), jwtService);

        AuthRequest request = new AuthRequest();
        request.setEmail("  User@Example.com ");
        request.setPassword("MySecret123");

        AuthResponse response = authService.signUp(request);

        assertEquals(1L, response.getId());
        assertEquals("user@example.com", response.getEmail());
        assertEquals("User registered successfully", response.getMessage());
        assertEquals("Bearer", response.getTokenType());
        assertNotNull(response.getToken());
        assertEquals("user@example.com", jwtService.validateAndParse(response.getToken()).email());
        assertNotNull(response.getCreatedAt());

        UserEntity saved = store.get("user@example.com");
        assertNotNull(saved);
        assertNotEquals("MySecret123", saved.getPassword());
        assertTrue(PasswordHasher.matches("MySecret123", saved.getPassword()));
    }

    @Test
    void signUpRejectsDuplicateEmailWithConflict() {
        Map<String, UserEntity> store = new HashMap<>();
        AuthService authService = new AuthService(inMemoryRepository(store), jwtService());

        AuthRequest request = new AuthRequest();
        request.setEmail("user@example.com");
        request.setPassword("MySecret123");
        authService.signUp(request);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> authService.signUp(request)
        );
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }

    @Test
    void signInSucceedsForValidCredentialsAndRejectsInvalidCredentials() {
        Map<String, UserEntity> store = new HashMap<>();
        JwtService jwtService = jwtService();
        AuthService authService = new AuthService(inMemoryRepository(store), jwtService);

        AuthRequest signUpRequest = new AuthRequest();
        signUpRequest.setEmail("user@example.com");
        signUpRequest.setPassword("MySecret123");
        authService.signUp(signUpRequest);

        AuthRequest validSignIn = new AuthRequest();
        validSignIn.setEmail("USER@example.com");
        validSignIn.setPassword("MySecret123");

        AuthResponse response = authService.signIn(validSignIn);
        assertEquals(1L, response.getId());
        assertEquals("user@example.com", response.getEmail());
        assertEquals("Sign in successful", response.getMessage());
        assertEquals("Bearer", response.getTokenType());
        assertNotNull(response.getToken());
        assertEquals(1L, jwtService.validateAndParse(response.getToken()).userId());

        AuthRequest wrongPassword = new AuthRequest();
        wrongPassword.setEmail("user@example.com");
        wrongPassword.setPassword("wrong");
        ResponseStatusException wrongEx = assertThrows(
                ResponseStatusException.class,
                () -> authService.signIn(wrongPassword)
        );
        assertEquals(HttpStatus.UNAUTHORIZED, wrongEx.getStatusCode());
    }
}
