package com.example.demo.service;

import com.example.demo.dto.UserDTO;
import com.example.demo.exceptions.UserNotFoundException;
import com.example.demo.exceptions.UsernameAlreadyExists;
import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Log4j2
public class UserService {

    private final UserRepository userRepo;
    @Lazy
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public User save(UserDTO dto) {
        validateUsernameUniqueness(dto.username(), null);
        validateEmailUniqueness(dto.email());

        if (!dto.password().equals(dto.confirmPassword())) {
            log.warn("Password and confirm password do not match for username: {}", dto.username());
            throw new IllegalArgumentException("Password and confirm password do not match");
        }

        User user = User.builder()
                .fullName(dto.fullName())
                .username(dto.username())
                .password(passwordEncoder.encode(dto.password()))
                .email(dto.email())
                .active(true)
                .deleted(false)
                .build();

        User savedUser = userRepo.save(user);
        log.info("User saved: {}", savedUser);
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
    public void deleteUserById(String id) {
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
    public List<User> getAllActiveUsers() {
        return userRepo.findAllActiveUsers();
    }

    @Transactional
    public List<User> getAllNotActiveUsers() {
        return userRepo.findAllNotActiveUsers();
    }

    @Transactional
    public List<User> getAllDeletedUsers() {
        return userRepo.findAllDeletedUsers();
    }

    @Transactional
    public List<User> getAllOrdered() {
        return userRepo.findAllOrdered();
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

    private void validateEmailUniqueness(String email) {
        if (userRepo.existsByEmail(email)) {
            log.warn("Email already exists: {}", email);
            throw new UsernameAlreadyExists("Email already exists: " + email);
        }
    }

    @Transactional
    void validateUsernameUniqueness(String newUsername, String currentUsername) {
        boolean existsByUsername = userRepo.existsByUsername(newUsername);
        if (currentUsername == null) {
            if (existsByUsername) {
                log.warn("Username already exists: {}", newUsername);
                throw new UsernameAlreadyExists("Username already exists: " + newUsername);
            }
        } else if (!currentUsername.equals(newUsername) && existsByUsername) {
            log.warn("Username already taken: {}", newUsername);
            throw new UsernameAlreadyExists("Username already exists: " + newUsername);
        }
    }
}
