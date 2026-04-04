package com.minimarketplace.service;

import com.minimarketplace.dto.request.RegisterRequest;
import com.minimarketplace.dto.response.UserResponse;
import com.minimarketplace.entity.User;

import java.util.List;

/**
 * Service interface for user management operations.
 */
public interface UserService {

    /**
     * Register a new user.
     */
    UserResponse registerUser(RegisterRequest request);

    /**
     * Get user by ID.
     */
    User getUserById(Long userId);

    /**
     * Get user by email.
     */
    User getUserByEmail(String email);

    /**
     * Get all users.
     */
    List<UserResponse> getAllUsers();

    /**
     * Check if email exists.
     */
    boolean emailExists(String email);
}
