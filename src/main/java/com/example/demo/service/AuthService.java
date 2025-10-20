package com.example.demo.service;

import com.example.demo.dto.AuthResponseDTO;
import com.example.demo.dto.UserDTO;
import com.example.demo.model.User;
import com.example.demo.security.JwtUtil;
import com.example.demo.security.RefreshToken;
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
    private final AuthResponseMapper authResponseMapper;

    @Transactional
    public AuthResponseDTO register(UserDTO userDTO) {
        log.info("Register request: {}", userDTO.username());
        User user = userService.save(userDTO);

        String accessToken = jwtUtil.generateToken(user.getUsername());
        RefreshToken refreshToken = refreshTokenService.create(user.getId());

        return authResponseMapper.toDTO(user, accessToken, refreshToken);
    }

    @Transactional(readOnly = true)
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
        RefreshToken refreshToken = refreshTokenService.create(user.getId());

        return authResponseMapper.toDTO(user, accessToken, refreshToken);
    }
}
