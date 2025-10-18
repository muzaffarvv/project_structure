package com.example.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record FileDTO(
        @NotNull  @NotBlank(message = "Name is required")
        String name,

        @Positive
        int size,

        @NotNull
        String url
) {}


