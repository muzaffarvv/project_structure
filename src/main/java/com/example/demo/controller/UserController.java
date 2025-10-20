package com.example.demo.controller;

import com.example.demo.dto.UserDTO;
import com.example.demo.exceptions.ResponseVO;
import com.example.demo.model.User;
import com.example.demo.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
@Log4j2
public class UserController {

    private final UserService userService;

    @PostMapping("/create")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ResponseVO<Boolean>> createUser(@Valid @RequestBody UserDTO userDTO) {
        log.info("Manually created user: {}", userDTO);
        String username = userDTO.username();
        User byUsername = userService.getByUsername(username);
        byUsername.setCreatedBy(userService.getByUsername("admin"));
        return ResponseEntity.ok(new ResponseVO<>(userService.save(userDTO) != null));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResponseVO<User>> updateUser(
            @PathVariable String id,
            @Valid @RequestBody UserDTO dto
    ) {
        log.info("Updating user with ID: {}", id);
        User updatedUser = userService.update(id, dto);
        log.info("User updated successfully: {}", updatedUser);
        return ResponseEntity.ok(new ResponseVO<>(updatedUser));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ResponseVO<String>> deleteUser(@PathVariable String id) {
        log.info("Deleting user with ID: {}", id);
        userService.deleteById(id);
        log.warn("User deleted (ID: {})", id);
        return ResponseEntity.ok(new ResponseVO<>("User deleted"));
    }

    @PatchMapping("/toggle/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ResponseVO<User>> toggleUserActive(@PathVariable String id) {
        log.info("Toggling active status for user ID: {}", id);
        User user = userService.toggleActiveStatus(id);
        log.info("User active status changed: {}", user);
        return ResponseEntity.ok(new ResponseVO<>(user));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ResponseVO<User>> getById(@PathVariable String id) {
        log.info("Fetching user by ID: {}", id);
        User user = userService.getById(id);
        return ResponseEntity.ok(new ResponseVO<>(user));
    }

    @GetMapping("/username/{username}")
    public ResponseEntity<ResponseVO<User>> getByUsername(@PathVariable String username) {
        log.info("Fetching user by username: {}", username);
        User user = userService.getByUsername(username);
        return ResponseEntity.ok(new ResponseVO<>(user));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ResponseVO<List<User>>> getAllUsers() {
        log.info("Fetching all users...");
        List<User> users = userService.getAllActive();
        return ResponseEntity.ok(new ResponseVO<>(users));
    }
}
