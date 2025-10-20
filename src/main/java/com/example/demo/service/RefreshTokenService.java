package com.example.demo.service;

import com.example.demo.repository.RefreshTokenRepository;
import com.example.demo.security.RefreshToken;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class RefreshTokenService {
    @Value("${jwt.refreshExpirationMs}")
    private Long refreshTokenDurationMs;

    private final RefreshTokenRepository refreshTokenRepository;
    private final UserService userService;

    public RefreshTokenService(RefreshTokenRepository repo, UserService userService) {
        this.refreshTokenRepository = repo;
        this.userService = userService;
    }

    public RefreshToken create(String userId) {
        var token = new RefreshToken();
        token.setUser(userService.getById(userId));
        token.setExpiresDate(Instant.now().plusMillis(refreshTokenDurationMs));
        token.setToken(UUID.randomUUID().toString());
        return refreshTokenRepository.save(token);
    }

    public boolean isTokenExpired(RefreshToken token) {
        return token.getExpiresDate().isBefore(Instant.now());
    }
}
