package com.linkvault.service;

import com.linkvault.dto.AuthRequest;
import com.linkvault.dto.AuthResponse;
import com.linkvault.entity.UserEntity;
import com.linkvault.repository.UserRepository;
import com.linkvault.security.JwtService;
import com.linkvault.util.PasswordHasher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Locale;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, JwtService jwtService) {
        this.userRepository = userRepository;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse signUp(AuthRequest request) {
        String normalizedEmail = normalizeEmail(request.getEmail());

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already registered");
        }

        LocalDateTime now = LocalDateTime.now();
        UserEntity user = new UserEntity();
        user.setEmail(normalizedEmail);
        user.setPassword(PasswordHasher.hash(request.getPassword()));
        user.setCreatedAt(now);
        user.setUpdatedAt(now);

        UserEntity saved = userRepository.save(user);
        String token = jwtService.generateToken(saved.getId(), saved.getEmail());

        return new AuthResponse(
                saved.getId(),
                saved.getEmail(),
                "User registered successfully",
                token,
                saved.getCreatedAt()
        );
    }

    @Transactional(readOnly = true)
    public AuthResponse signIn(AuthRequest request) {
        String normalizedEmail = normalizeEmail(request.getEmail());

        UserEntity user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Invalid email or password"));

        if (!PasswordHasher.matches(request.getPassword(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }

        String token = jwtService.generateToken(user.getId(), user.getEmail());

        return new AuthResponse(
                user.getId(),
                user.getEmail(),
                "Sign in successful",
                token,
                user.getCreatedAt()
        );
    }

    private static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
