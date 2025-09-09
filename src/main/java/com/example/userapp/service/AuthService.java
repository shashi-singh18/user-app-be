package com.example.userapp.service;

import com.example.userapp.dto.*;
import com.example.userapp.entity.User;
import com.example.userapp.exception.AuthenticationFailedException;
import com.example.userapp.exception.EmailAlreadyExistsException;
import com.example.userapp.exception.UserNotFoundException;
import com.example.userapp.repository.UserRepository;
import com.example.userapp.security.Role;
import com.example.userapp.security.jwt.JwtService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.security.authentication.*;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class AuthService {

    private final UserRepository repo;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authManager;
    private final JwtService jwtService;
    private final ObjectMapper objectMapper;

    public AuthService(UserRepository repo, PasswordEncoder encoder,
                       AuthenticationManager authManager, JwtService jwtService, ObjectMapper objectMapper) {
        this.repo = repo;
        this.encoder = encoder;
        this.authManager = authManager;
        this.jwtService = jwtService;
        this.objectMapper = objectMapper;
    }

    public UserResponse register(RegisterUserRequest req) {
        if (repo.existsByEmail(req.email())) {
            throw new EmailAlreadyExistsException("Email already registered: " + req.email());
        }

        User user = User.builder()
                .name(req.name())
                .email(req.email())
                .age(req.age())
                .password(encoder.encode(req.password()))
                .roles(Set.of(Role.USER))
                .build();

        repo.save(user);
        return objectMapper.convertValue(user, UserResponse.class);
    }

    public AuthResponse login(AuthRequest req) {
        try {
            var auth = new UsernamePasswordAuthenticationToken(req.email(), req.password());
            authManager.authenticate(auth);
        } catch (Exception e) {
            throw new AuthenticationFailedException("Invalid email or password");
        }
        var user = repo.findByEmail(req.email())
                .orElseThrow(() -> new UserNotFoundException("User not found: " + req.email()));
        var userDetails = toUserDetails(user);
        String token = jwtService.generateToken(userDetails, Map.of("roles", user.getRoles()));

        return new AuthResponse(token);
    }

    private UserDetails toUserDetails(User u) {
        var authorities = u.getRoles().stream()
                .map(r -> "ROLE_" + r.name()).map(org.springframework.security.core.authority.SimpleGrantedAuthority::new)
                .toList();
        return org.springframework.security.core.userdetails.User
                .withUsername(u.getEmail())
                .password(u.getPassword())
                .authorities(authorities)
                .build();
    }
}
