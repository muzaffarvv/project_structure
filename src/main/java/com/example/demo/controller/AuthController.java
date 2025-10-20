package com.example.demo.controller;

import com.example.demo.dto.AuthResponseDTO;
import com.example.demo.dto.LoginDTO;
import com.example.demo.dto.UserDTO;
import com.example.demo.exceptions.ResponseVO;
import com.example.demo.repository.RefreshTokenRepository;
import com.example.demo.security.JwtUtil;
import com.example.demo.service.AuthService;
import com.example.demo.service.RefreshTokenService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Log4j2
public class AuthController {

    private final AuthService authService;
    private final JwtUtil jwtUtil;
    private final RefreshTokenRepository refreshTokenRepo;
    private final RefreshTokenService refreshTokenService;

    @PostMapping("/register")
    public ResponseEntity<ResponseVO<AuthResponseDTO>> register(@Valid @RequestBody UserDTO userDTO) {
        log.info("Register request received for username: {}", userDTO.username());
        AuthResponseDTO response = authService.register(userDTO);
        return ResponseEntity.ok(new ResponseVO<>(response));
    }

    @PostMapping("/login")
    public ResponseEntity<ResponseVO<AuthResponseDTO>> login(@Valid @RequestBody LoginDTO loginDTO) {
        log.info("Login request received for username: {}", loginDTO.username());
        AuthResponseDTO response = authService.login(loginDTO.username(), loginDTO.password());
        return ResponseEntity.ok(new ResponseVO<>(response));
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(@RequestBody Map<String, String> payload) {
        String requestToken = payload.get("refreshToken");
        return refreshTokenRepo.findByToken(requestToken)
                .map(token -> {
                            if (refreshTokenService.isTokenExpired(token)) {
                                refreshTokenRepo.delete(token);
                                return ResponseEntity.ok(new ResponseVO<>(token));
                            }
                            String newJwt = jwtUtil.generateToken(token.getUser().getUsername());
                            return ResponseEntity.ok(Map.of("token", newJwt));
                        })
                .orElse(ResponseEntity.badRequest().body("Invalid refresh token"));

    }

    @PostMapping("/logout")
    public ResponseEntity<?> logoutUser(@RequestBody Map<String, String> payload) {
        String requestToken = payload.get("refreshToken");

        if (requestToken == null || requestToken.isBlank()) {
            return ResponseEntity.badRequest().body("Refresh token is required.");
        }

        return refreshTokenRepo.findByToken(requestToken)
                .map(token -> {
                    refreshTokenRepo.delete(token);
                    return ResponseEntity.ok("Logged out");
                })
                .orElse(ResponseEntity.badRequest().body("Invalid refresh token."));
    }


}
