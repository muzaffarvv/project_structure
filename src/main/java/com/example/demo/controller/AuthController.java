package com.example.demo.controller;

import com.example.demo.dto.LoginDTO;
import com.example.demo.dto.UserDTO;
import com.example.demo.exceptions.ResponseVO;
import com.example.demo.model.User;
import com.example.demo.security.JwtUtil;
import com.example.demo.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Log4j2
public class AuthController {

    private final AuthService authService;
    private final JwtUtil jwtUtil;

    @PostMapping("/register")
    public ResponseEntity<ResponseVO<String>> register(@Valid @RequestBody UserDTO userDTO) {
        log.info("Register request received for username: {}", userDTO.username());
        User newUser = authService.register(userDTO);
        String token = jwtUtil.generateToken(newUser.getUsername());
        log.info("User registered successfully: {}", newUser.getUsername());
        return ResponseEntity.ok(new ResponseVO<>("Bearer " + token));
    }

    @PostMapping("/login")
    public ResponseEntity<ResponseVO<String>> login(@Valid @RequestBody LoginDTO loginDTO) {
        log.info("Login request received for username: {}", loginDTO.username());
        User user = authService.login(loginDTO.username(), loginDTO.password());
        String token = jwtUtil.generateToken(user.getUsername());
        log.info("User logged in successfully: {}", user.getUsername());
        return ResponseEntity.ok(new ResponseVO<>("Bearer " + token));
    }
}
