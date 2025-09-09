package com.example.userapp.dto;

import jakarta.validation.constraints.*;

public record RegisterUserRequest(
        @NotBlank String name,
        @Email @NotBlank String email,
        @NotNull Integer age,
        @NotBlank String password
) {}
