package com.example.userapp.controller;

import com.example.userapp.dto.*;
import com.example.userapp.security.CustomUserDetails;
import com.example.userapp.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user")
@CrossOrigin(origins = "http://localhost:4200")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PreAuthorize("hasAnyRole('ADMIN','SUPERUSER')")
    @PostMapping
    public ResponseEntity<ApiResponse<UserResponse>> createUser(@RequestBody CreateUserRequest req) {
        UserResponse user = userService.createUser(req);
        ApiResponse<UserResponse> response = new ApiResponse<>(
                "User created successfully",
                user,
                HttpStatus.CREATED.value()
        );
        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasAnyRole('ADMIN','SUPERUSER', 'USER')")
    @GetMapping
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUser() {
        List<UserResponse> users = userService.getAllUser();
        ApiResponse<List<UserResponse>> response = new ApiResponse<>(
                "Display users",
                users,
                HttpStatus.OK.value()
        );
        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasAnyRole('ADMIN','SUPERUSER', 'USER')")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable Long id) {
        UserResponse user = userService.getUserById(id);
        ApiResponse<UserResponse> response = new ApiResponse<>(
                "Display user",
                user,
                HttpStatus.OK.value()
        );
        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasAnyRole('ADMIN','SUPERUSER')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteUserById(@PathVariable Long id) {
        userService.deleteUserById(id);
        ApiResponse<Void> response = new ApiResponse<>(
                "User deleted successfully for id: " + id,
                null,
                HttpStatus.OK.value()
        );
        return ResponseEntity.ok(response);
    }

    @PutMapping("/me")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPERUSER', 'USER')")
    public ResponseEntity<ApiResponse<UserResponse>> updateSelf(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @RequestBody UserSelfUpdateRequest req) {

        UserResponse updatedUser = userService.updateSelf(currentUser.getId(), req);
        ApiResponse<UserResponse> response = new ApiResponse<>(
                "User updated successfully",
                updatedUser,
                HttpStatus.OK.value()
        );
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPERUSER')")
    public ResponseEntity<ApiResponse<UserResponse>> updateUser(
            @PathVariable Long id,
            @RequestBody UpdateUserRequest req) {

        UserResponse updatedUser = userService.updateUser(id, req);
        ApiResponse<UserResponse> response = new ApiResponse<>(
                "User updated successfully",
                updatedUser,
                HttpStatus.OK.value()
        );
        return ResponseEntity.ok(response);
    }
}
