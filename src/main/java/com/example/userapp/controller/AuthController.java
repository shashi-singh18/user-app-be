package com.example.userapp.controller;

import com.example.userapp.dto.*;
import com.example.userapp.entity.User;
import com.example.userapp.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:4200")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserResponse>> register(@Valid @RequestBody RegisterUserRequest req) {
        UserResponse savedUser = authService.register(req);
        ApiResponse<UserResponse> response = new ApiResponse<>(
                "User registered successfully",
                savedUser,
                HttpStatus.CREATED.value()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody AuthRequest req) {
        AuthResponse authResponse = authService.login(req);
        ApiResponse<AuthResponse> response = new ApiResponse<>(
                "Login successful",
                authResponse,
                HttpStatus.OK.value()
        );
        return ResponseEntity.ok(response);
    }
}
