package com.example.demo.service;

import com.example.demo.dto.UserDTO;
import com.example.demo.exceptions.UserNotFoundException;
import com.example.demo.exceptions.UsernameAlreadyExists;
import com.example.demo.exceptions.ValidationException;
import com.example.demo.model.AuthRole;
import com.example.demo.model.User;
import com.example.demo.repository.UserRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Log4j2
public class UserService {

    private final UserRepo userRepo;
    @Lazy
    private final PasswordEncoder passwordEncoder;
    private final AuthRoleService authRoleService;

    @Transactional
    public User save(UserDTO dto) {
        Map<String, String> validationErrors = new HashMap<>();

        if (userRepo.existsByUsername(dto.username())) {
            validationErrors.put("username", "Username already exists: " + dto.username());
        }

        if (userRepo.existsByEmail(dto.email())) {
            validationErrors.put("email", "Email already exists: " + dto.email());
        }

        if (!dto.password().equals(dto.confirmPassword())) {
            validationErrors.put("password", "Password and confirm password do not match");
        }

        if (!validationErrors.isEmpty()) {
            throw new ValidationException(validationErrors);
        }

        AuthRole userRole = authRoleService.getByCode("ROLE_USER");

        User user = User.builder()
                .fullName(dto.fullName())
                .username(dto.username())
                .password(passwordEncoder.encode(dto.password()))
                .email(dto.email())
                .roles(Collections.singleton(userRole))
                .active(true)
                .deleted(false)
                .build();

        User savedUser = userRepo.save(user);
        log.info("User saved with default role USER: {}", savedUser);
        return savedUser;
    }

    @Transactional
    public User update(String id, UserDTO dto) {
        User user = getById(id);
        validateUsernameUniqueness(dto.username(), user.getUsername());

        user.setFullName(dto.fullName());
        user.setUsername(dto.username());
        if (dto.password() != null && !dto.password().isBlank()) {
            user.setPassword(passwordEncoder.encode(dto.password()));
        }

        User updatedUser = userRepo.save(user);
        log.info("User updated: {}", updatedUser);
        return updatedUser;
    }

    @Transactional
    public void deleteById(String id) {
        User user = getById(id);
        user.setDeleted(true);
        user.setActive(false);
        userRepo.save(user);
        log.warn("User was deleted and deactivated: {}", user);
    }

    @Transactional
    public User toggleActiveStatus(String id) {
        User user = getById(id);
        boolean newStatus = !user.isActive();
        user.setActive(newStatus);
        userRepo.save(user);
        log.info("User active status changed to {} for user: {}", newStatus, user);
        return user;
    }

    @Transactional
    public List<User> getAllActive() {
        return userRepo.findAllActiveUsers();
    }

    @Transactional
    public List<User> getAllNotActive() {
        return userRepo.findAllNotActiveUsers();
    }

    @Transactional
    public List<User> getAllDeleted() {
        return userRepo.findAllDeletedUsers();
    }

    @Transactional
    public List<User> getAllOrdered() {
        return userRepo.findAllOrdered();
    }

    @Transactional
    public void saveAdmin(User admin) {
        if (userRepo.existsByUsername(admin.getUsername())) {
            log.warn("Admin already exists: {}", admin.getUsername());
            userRepo.findByUsername(admin.getUsername()).orElseThrow();
            return;
        }
        userRepo.save(admin);
    }

    @Transactional(readOnly = true)
    public User getById(String id) {
        return userRepo.findActiveById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found (id: " + id + ")"));
    }

    @Transactional
    public User getByUsername(String username) {
        return userRepo.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("User not found (username: " + username + ")"));
    }

    @Transactional
    void validateUsernameUniqueness(String newUsername, String currentUsername) {
        boolean existsByUsername = userRepo.existsByUsername(newUsername);

        if (!newUsername.equals(currentUsername) && existsByUsername) {
            log.warn("Username already exists: {}", newUsername);
            throw new UsernameAlreadyExists("Username already exists: " + newUsername);
        }
    }

}
