package com.minimarketplace.service;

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
import com.minimarketplace.service.impl.AdminServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for AdminService.
 */
@ExtendWith(MockitoExtension.class)
class AdminServiceTest {

    static {
        System.setProperty("net.bytebuddy.experimental", "true");
    }

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private AdminServiceImpl adminService;

    private User user;
    private Role sellerRole;
    private UserResponse userResponse;

    @BeforeEach
    void setUp() {
        sellerRole = new Role(RoleName.SELLER);
        sellerRole.setId(2L);

        user = User.builder()
                .id(1L)
                .fullName("John Seller")
                .email("john@test.com")
                .enabled(true)
                .build();

        userResponse = UserResponse.builder()
                .id(1L)
                .fullName("John Seller")
                .email("john@test.com")
                .enabled(true)
                .build();
    }

    @Test
    @DisplayName("Update user status - Success")
    void updateUserStatus_Success() {
        // Arrange
        AdminUserStatusUpdateRequest request = new AdminUserStatusUpdateRequest(false);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(userMapper.toResponse(user)).thenReturn(userResponse);

        // Act
        UserResponse result = adminService.updateUserStatus(1L, request);

        // Assert
        assertThat(result).isNotNull();
        verify(userRepository, times(1)).save(user);
        assertThat(user.getEnabled()).isFalse();
    }

    @Test
    @DisplayName("Update user status - User not found")
    void updateUserStatus_UserNotFound() {
        // Arrange
        AdminUserStatusUpdateRequest request = new AdminUserStatusUpdateRequest(false);
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> adminService.updateUserStatus(999L, request))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("Update user role - Success")
    void updateUserRole_Success() {
        // Arrange
        AdminUserRoleUpdateRequest request = new AdminUserRoleUpdateRequest("SELLER");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(roleRepository.findByName(RoleName.SELLER)).thenReturn(Optional.of(sellerRole));
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(userMapper.toResponse(user)).thenReturn(userResponse);

        // Act
        UserResponse result = adminService.updateUserRole(1L, request);

        // Assert
        assertThat(result).isNotNull();
        verify(userRepository, times(1)).save(user);
    }

    @Test
    @DisplayName("Update user role - Invalid role")
    void updateUserRole_InvalidRole() {
        // Arrange
        AdminUserRoleUpdateRequest request = new AdminUserRoleUpdateRequest("INVALID");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        // Act & Assert
        assertThatThrownBy(() -> adminService.updateUserRole(1L, request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid role");
    }

    @Test
    @DisplayName("Delete user - Success")
    void deleteUser_Success() {
        // Arrange
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        doNothing().when(userRepository).delete(user);

        // Act
        adminService.deleteUser(1L);

        // Assert
        verify(userRepository, times(1)).delete(user);
    }
}
