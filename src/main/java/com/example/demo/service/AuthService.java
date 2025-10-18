package com.example.demo.service;

import com.example.demo.dto.UserDTO;
import com.example.demo.model.User;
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

    @Transactional
    public User register(UserDTO userDTO) {
        log.info("Register request: {}", userDTO.username());
        return userService.save(userDTO);
    }

    @Transactional(readOnly = true)
    public User login(String username, String password) {
        log.info("Login attempt for username: {}", username);

        User user = userService.getByUsername(username);

        if (!user.isActive() || user.isDeleted()) {
            throw new IllegalStateException("User is not active or deleted");
        }

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new IllegalArgumentException("Invalid username or password");
        }

        return user;
    }
}


