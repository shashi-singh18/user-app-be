package com.example.userapp.dto;

import java.util.Set;

public record UserResponse(
        Long id,
        String name,
        String email,
        int age,
        Set<String> roles
) {}
