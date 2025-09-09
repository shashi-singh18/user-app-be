package com.example.userapp.service;

import com.example.userapp.dto.CreateUserRequest;
import com.example.userapp.dto.UpdateUserRequest;
import com.example.userapp.dto.UserResponse;
import com.example.userapp.dto.UserSelfUpdateRequest;
import com.example.userapp.entity.User;
import com.example.userapp.exception.EmailAlreadyExistsException;
import com.example.userapp.exception.UserNotFoundException;
import com.example.userapp.repository.UserRepository;
import com.example.userapp.security.Role;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService{
    private final ObjectMapper objectMapper;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(ObjectMapper objectMapper, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.objectMapper = objectMapper;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserResponse createUser(CreateUserRequest req) {
        if (userRepository.existsByEmail(req.email())) {
            throw new EmailAlreadyExistsException("Email already registered: " + req.email());
        }

        User user = objectMapper.convertValue(req, User.class);
        // 🔒 Encrypt password before saving
        user.setPassword(passwordEncoder.encode(req.password()));
        User savedUser = userRepository.save(user);
        return objectMapper.convertValue(savedUser, UserResponse.class);
    }

    @Override
    public List<UserResponse> getAllUser() {
        List<User> users = userRepository.findAll();
        List<UserResponse> userResponseList = new ArrayList<>();
        users.forEach(user -> userResponseList.add(objectMapper.convertValue(user, UserResponse.class)));
        return userResponseList;
    }

    @Override
    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));
        return objectMapper.convertValue(user, UserResponse.class);
    }

    @Override
    public void deleteUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));
        userRepository.deleteById(id);
    }

    @Override
    public UserResponse updateSelf(Long id, UserSelfUpdateRequest req) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));

        if (req.name() != null) user.setName(req.name());

        if (req.email() != null && !req.email().equals(user.getEmail())) {
            if (userRepository.existsByEmail(req.email())) {
                throw new EmailAlreadyExistsException("Email already registered: " + req.email());
            }
            user.setEmail(req.email());
        }

        if (req.age() != null) user.setAge(req.age());

        if (req.password() != null) user.setPassword(passwordEncoder.encode(req.password()));

        userRepository.save(user);
        return objectMapper.convertValue(user, UserResponse.class);
    }

    @Override
    public UserResponse updateUser(Long id, UpdateUserRequest req) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));

        if (req.name() != null) user.setName(req.name());

        if (req.email() != null && !req.email().equals(user.getEmail())) {
            if (userRepository.existsByEmail(req.email())) {
                throw new EmailAlreadyExistsException("Email already registered: " + req.email());
            }
            user.setEmail(req.email());
        }

        if (req.age() != null) user.setAge(req.age());

        if (req.password() != null) user.setPassword(passwordEncoder.encode(req.password()));

        if (req.roles() != null && !req.roles().isEmpty()) {
            Set<Role> roleSet = req.roles().stream()
                    .map(r -> Role.valueOf(r.toUpperCase()))
                    .collect(Collectors.toSet());
            user.setRoles(roleSet);
        }

        userRepository.save(user);
        return objectMapper.convertValue(user, UserResponse.class);
    }
}
