package com.minimarketplace.controller.api;

import com.minimarketplace.dto.request.LoginRequest;
import com.minimarketplace.dto.request.RegisterRequest;
import com.minimarketplace.dto.response.ApiResponse;
import com.minimarketplace.dto.response.AuthResponse;
import com.minimarketplace.dto.response.UserResponse;
import com.minimarketplace.security.CustomUserDetails;
import com.minimarketplace.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.stream.Collectors;

/**
 * REST controller for authentication endpoints.
 * Handles user registration and login.
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final UserService userService;
    private final AuthenticationManager authenticationManager;

    /**
     * POST /api/v1/auth/register - Register a new user
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserResponse>> registerUser(
            @Valid @RequestBody RegisterRequest request) {
        log.info("Registration request received for email: {}", request.getEmail());

        UserResponse userResponse = userService.registerUser(request);

        ApiResponse<UserResponse> response = ApiResponse.created(
                userResponse,
                "User registered successfully"
        );

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * POST /api/v1/auth/login - Authenticate user
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request) {
        log.info("Login request received for email: {}", request.getEmail());

        // Authenticate user
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

        // Build response
        AuthResponse authResponse = AuthResponse.builder()
                .userId(userDetails.getId())
                .email(userDetails.getEmail())
                .fullName(userDetails.getFullName())
                .roles(userDetails.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority)
                        .map(auth -> auth.replace("ROLE_", ""))
                        .collect(Collectors.toSet()))
                .message("Login successful")
                .build();

        ApiResponse<AuthResponse> response = ApiResponse.success(
                authResponse,
                "Login successful"
        );

        return ResponseEntity.ok(response);
    }

    /**
     * POST /api/v1/auth/logout - Logout user
     */
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Object>> logout() {
        SecurityContextHolder.clearContext();

        ApiResponse<Object> response = ApiResponse.success(
                null,
                "Logout successful"
        );

        return ResponseEntity.ok(response);
    }
}
