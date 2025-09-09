package com.example.userapp.service;

import com.example.userapp.dto.*;
import com.example.userapp.entity.User;

import java.util.List;

public interface UserService {
    UserResponse createUser(CreateUserRequest req);
    List<UserResponse> getAllUser();
    UserResponse getUserById(Long id);
    void deleteUserById(Long id);
    UserResponse updateSelf(Long id, UserSelfUpdateRequest req);
    UserResponse updateUser(Long id, UpdateUserRequest req);
}
