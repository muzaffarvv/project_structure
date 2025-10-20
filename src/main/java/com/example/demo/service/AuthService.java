package com.example.demo.service;

import com.example.demo.dto.AuthResponseDTO;
import com.example.demo.dto.UserDTO;
import com.example.demo.exceptions.TokenException;
import com.example.demo.model.User;
import com.example.demo.security.JwtUtil;
import com.example.demo.security.RefreshToken;
import com.example.demo.utils.AuthResponseBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Log4j2
public class AuthService {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final RefreshTokenService refreshTokenService;

    @Transactional
    public boolean register(UserDTO userDTO) {
        log.info("Register request: {}", userDTO.username());
        User savedUser = userService.save(userDTO);

        if (savedUser != null) {
            log.info("User registered successfully: {}", savedUser.getUsername());
            savedUser.setCreatedBy(savedUser);
            return true;
        } else {
            log.warn("User registration failed for: {}", userDTO.username());
            return false;
        }
    }


    @Transactional
    public AuthResponseDTO login(String username, String password) {
        log.info("Login attempt for username: {}", username);

        User user = userService.getByUsername(username);

        if (!user.isActive() || user.isDeleted()) {
            throw new IllegalStateException("User is not active or deleted");
        }

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new IllegalArgumentException("Invalid username or password");
        }

        String accessToken = jwtUtil.generateToken(username);
        RefreshToken refreshToken = refreshTokenService.create(user);

        return AuthResponseBuilder.toDTO(user, accessToken, refreshToken);
    }

    @Transactional
    public AuthResponseDTO.TokenInfo refreshToken(String refreshToken) {

        RefreshToken token = refreshTokenService.getByToken(refreshToken)
                .orElseThrow(() -> new TokenException("Refresh token not found"));

        if (refreshTokenService.isTokenExpired(token)) {
            refreshTokenService.delete(token);
            throw new TokenException("Refresh token expired. Please Login again.");
        }

        User user = token.getUser();

        refreshTokenService.delete(token);

        String newAccessToken = jwtUtil.generateToken(user.getUsername());
        RefreshToken newRefreshToken = refreshTokenService.create(user);

        return AuthResponseDTO.TokenInfo.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken.getToken())
                .expiryTime(newRefreshToken.getExpiresDate())
                .build();

    }
}
