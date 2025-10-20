package com.example.demo.controller;

import com.example.demo.dto.AuthResponseDTO;
import com.example.demo.dto.LoginDTO;
import com.example.demo.dto.UserDTO;
import com.example.demo.exceptions.ResponseVO;
import com.example.demo.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Log4j2
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<ResponseVO<Boolean>> register(@Valid @RequestBody UserDTO userDTO) {
        boolean isRegistered = authService.register(userDTO);
        log.info("User registered: {}", isRegistered);
        return ResponseEntity.ok(new ResponseVO<>(isRegistered));
    }

    @PostMapping("/login")
    public ResponseEntity<ResponseVO<AuthResponseDTO>> login(@Valid @RequestBody LoginDTO loginDTO) {
        log.info("Login request received for username: {}", loginDTO.username());
        AuthResponseDTO user = authService.login(loginDTO.username(), loginDTO.password());
        log.info("User logged in successfully: {}", user.getUser().getUsername());
        return ResponseEntity.ok(new ResponseVO<>(user));
    }

    @PostMapping("/refresh")
    public ResponseEntity<ResponseVO<AuthResponseDTO.TokenInfo>> refreshToken(@RequestBody Map<String, String> request) {
        String refreshToken = request.get("refreshToken");
        AuthResponseDTO.TokenInfo tokenInfo = authService.refreshToken(refreshToken);
        return ResponseEntity.ok(new ResponseVO<>(tokenInfo));
    }


}
