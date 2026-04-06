package com.minimarketplace.service;

import com.minimarketplace.dto.request.RegisterRequest;
import com.minimarketplace.dto.response.UserResponse;
import com.minimarketplace.entity.Role;
import com.minimarketplace.entity.User;
import com.minimarketplace.enums.RoleName;
import com.minimarketplace.exception.DuplicateResourceException;
import com.minimarketplace.exception.ResourceNotFoundException;
import com.minimarketplace.mapper.UserMapper;
import com.minimarketplace.repository.RoleRepository;
import com.minimarketplace.repository.UserRepository;
import com.minimarketplace.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit tests for UserService.
 */
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    static {
        System.setProperty("net.bytebuddy.experimental", "true");
    }

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserServiceImpl userService;

    private User user;
    private Role buyerRole;
    private RegisterRequest registerRequest;
    private UserResponse userResponse;

    @BeforeEach
    void setUp() {
        buyerRole = new Role(RoleName.BUYER);
        buyerRole.setId(1L);

        user = User.builder()
                .id(1L)
                .fullName("Alice Buyer")
                .email("alice@test.com")
                .password("encoded_password")
                .enabled(true)
                .build();
        user.addRole(buyerRole);

        registerRequest = RegisterRequest.builder()
                .fullName("Alice Buyer")
                .email("alice@test.com")
                .password("password123")
                .role("BUYER")
                .build();

        userResponse = UserResponse.builder()
                .id(1L)
                .fullName("Alice Buyer")
                .email("alice@test.com")
                .enabled(true)
                .build();
    }

    @Test
    @DisplayName("Register user - Success")
    void registerUser_Success() {
        // Arrange
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(roleRepository.findByName(RoleName.BUYER)).thenReturn(Optional.of(buyerRole));
        when(passwordEncoder.encode(anyString())).thenReturn("encoded_password");
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(userMapper.toResponse(user)).thenReturn(userResponse);

        // Act
        UserResponse result = userService.registerUser(registerRequest);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getEmail()).isEqualTo("alice@test.com");
        verify(userRepository, times(1)).save(any(User.class));
        verify(passwordEncoder, times(1)).encode("password123");
    }

    @Test
    @DisplayName("Register user - Duplicate email")
    void registerUser_DuplicateEmail() {
        // Arrange
        when(userRepository.existsByEmail("alice@test.com")).thenReturn(true);

        // Act & Assert
        assertThatThrownBy(() -> userService.registerUser(registerRequest))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("email");
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Register user - Invalid role")
    void registerUser_InvalidRole() {
        // Arrange
        registerRequest.setRole("INVALID_ROLE");

        // Act & Assert
        assertThatThrownBy(() -> userService.registerUser(registerRequest))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid role");
    }

    @Test
    @DisplayName("Register user - Cannot register as ADMIN")
    void registerUser_CannotRegisterAsAdmin() {
        // Arrange
        registerRequest.setRole("ADMIN");

        // Act & Assert
        assertThatThrownBy(() -> userService.registerUser(registerRequest))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("ADMIN");
    }

    @Test
    @DisplayName("Get user by ID - Success")
    void getUserById_Success() {
        // Arrange
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        // Act
        User result = userService.getUserById(1L);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("Get user by ID - Not found")
    void getUserById_NotFound() {
        // Arrange
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> userService.getUserById(999L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("Get user by email - Success")
    void getUserByEmail_Success() {
        // Arrange
        when(userRepository.findByEmail("alice@test.com")).thenReturn(Optional.of(user));

        // Act
        User result = userService.getUserByEmail("alice@test.com");

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getEmail()).isEqualTo("alice@test.com");
    }

    @Test
    @DisplayName("Email exists - Returns true")
    void emailExists_ReturnsTrue() {
        // Arrange
        when(userRepository.existsByEmail("alice@test.com")).thenReturn(true);

        // Act
        boolean result = userService.emailExists("alice@test.com");

        // Assert
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("Email exists - Returns false")
    void emailExists_ReturnsFalse() {
        // Arrange
        when(userRepository.existsByEmail("nonexistent@test.com")).thenReturn(false);

        // Act
        boolean result = userService.emailExists("nonexistent@test.com");

        // Assert
        assertThat(result).isFalse();
    }
}
