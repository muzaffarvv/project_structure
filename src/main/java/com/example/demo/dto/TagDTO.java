package com.example.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record TagDTO(
        @NotNull @NotBlank(message = "Name is required")
        String name
) {}

