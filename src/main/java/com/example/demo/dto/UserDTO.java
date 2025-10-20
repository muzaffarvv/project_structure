package com.example.demo.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UserDTO(

        @NotBlank(message = "Full name is required")
        String fullName,

        // check minimum size
        @NotNull @NotBlank(message = "Username is required")
        String username,

        // check minimum size
        @NotNull @NotBlank(message = "Password is required")
        String password,

        @NotBlank(message = "Confirm password is required")
        String confirmPassword,

        @Email(message = "Invalid email format")
        String email
) {
}
