package com.example.demo.service;

import com.example.demo.model.User;
import com.example.demo.repository.RefreshTokenRepo;
import com.example.demo.security.RefreshToken;
import com.example.demo.utils.SHA256Hashing;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    @Value("${jwt.refreshExpirationMs}")
    private Long refreshTokenDurationMs;
    private final RefreshTokenRepo refreshTokenRepo;

    @Transactional
    public RefreshToken create(User user) {
        var token = new RefreshToken();
        token.setUser(user);
        token.setCreatedBy(user);
        token.setExpiresDate(Instant.now().plusMillis(refreshTokenDurationMs));

        token.setToken(SHA256Hashing.generateSHA256Hash(UUID.randomUUID().toString()));

        return refreshTokenRepo.save(token);
    }

    public boolean isTokenExpired(RefreshToken token) {
        return token.getExpiresDate().isBefore(Instant.now());
    }

    @Transactional
    public Optional<RefreshToken> getByToken(String token) {
        return refreshTokenRepo.findByToken(token);
    }

    @Transactional
    public void delete(RefreshToken token) {
        refreshTokenRepo.delete(token);
    }
}
