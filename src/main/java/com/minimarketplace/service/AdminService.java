package com.minimarketplace.service;

import com.minimarketplace.dto.request.AdminUserRoleUpdateRequest;
import com.minimarketplace.dto.request.AdminUserStatusUpdateRequest;
import com.minimarketplace.dto.response.UserResponse;

/**
 * Service interface for admin operations.
 */
public interface AdminService {

    /**
     * Update user status (enable/disable).
     */
    UserResponse updateUserStatus(Long userId, AdminUserStatusUpdateRequest request);

    /**
     * Update user role.
     */
    UserResponse updateUserRole(Long userId, AdminUserRoleUpdateRequest request);

    /**
     * Delete user (admin only).
     */
    void deleteUser(Long userId);
}
