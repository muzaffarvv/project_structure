package com.example.demo.controller;

import com.example.demo.dto.UserDTO;
import com.example.demo.exceptions.ResponseVO;
import com.example.demo.model.User;
import com.example.demo.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
@Log4j2
public class UserController {

    private final UserService userService;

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
    public ResponseEntity<ResponseVO<String>> deleteUser(@PathVariable String id) {
        log.info("Deleting user with ID: {}", id);
        userService.deleteUserById(id);
        log.warn("User deleted (ID: {})", id);
        return ResponseEntity.ok(new ResponseVO<>("User deleted successfully!"));
    }

    @PatchMapping("/toggle/{id}")
    public ResponseEntity<ResponseVO<User>> toggleUserActive(@PathVariable String id) {
        log.info("Toggling active status for user ID: {}", id);
        User user = userService.toggleActiveStatus(id);
        log.info("User active status changed: {}", user);
        return ResponseEntity.ok(new ResponseVO<>(user));
    }

    @GetMapping("/{id}")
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
    public ResponseEntity<ResponseVO<List<User>>> getAllUsers() {
        log.info("Fetching all users...");
        List<User> users = userService.getAllActiveUsers();
        return ResponseEntity.ok(new ResponseVO<>(users));
    }
}
