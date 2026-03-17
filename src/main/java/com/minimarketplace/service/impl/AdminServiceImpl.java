package com.minimarketplace.service.impl;

import com.minimarketplace.dto.request.AdminUserRoleUpdateRequest;
import com.minimarketplace.dto.request.AdminUserStatusUpdateRequest;
import com.minimarketplace.dto.response.UserResponse;
import com.minimarketplace.entity.Role;
import com.minimarketplace.entity.User;
import com.minimarketplace.enums.RoleName;
import com.minimarketplace.exception.ResourceNotFoundException;
import com.minimarketplace.mapper.UserMapper;
import com.minimarketplace.repository.RoleRepository;
import com.minimarketplace.repository.UserRepository;
import com.minimarketplace.service.AdminService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementation of AdminService.
 * Contains business logic for administrative operations.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserMapper userMapper;

    @Override
    public UserResponse updateUserStatus(Long userId, AdminUserStatusUpdateRequest request) {
        log.info("Updating user status for user ID: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        user.setEnabled(request.getEnabled());
        User updatedUser = userRepository.save(user);
        log.info("User status updated: {}", updatedUser.getId());

        return userMapper.toResponse(updatedUser);
    }

    @Override
    public UserResponse updateUserRole(Long userId, AdminUserRoleUpdateRequest request) {
        log.info("Updating user role for user ID: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        // Parse role name
        RoleName roleName;
        try {
            roleName = RoleName.valueOf(request.getRoleName().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid role: " + request.getRoleName());
        }

        // Find role entity
        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new ResourceNotFoundException("Role", "name", roleName));

        // Clear existing roles and add new role
        user.getRoles().clear();
        user.addRole(role);

        User updatedUser = userRepository.save(user);
        log.info("User role updated: {}", updatedUser.getId());

        return userMapper.toResponse(updatedUser);
    }

    @Override
    public void deleteUser(Long userId) {
        log.info("Deleting user ID: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        userRepository.delete(user);
        log.info("User deleted: {}", userId);
    }
}
