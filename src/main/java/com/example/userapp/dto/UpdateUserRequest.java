package com.example.userapp.dto;

import jakarta.validation.constraints.*;
import java.util.Set;

public record UpdateUserRequest(
        @NotNull Long id,
        @NotBlank String name,
        @Email @NotBlank String email,
        @NotNull Integer age,
        @NotBlank String password,
        Set<String> roles
) {}
