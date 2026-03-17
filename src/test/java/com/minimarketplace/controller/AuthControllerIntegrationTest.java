package com.minimarketplace.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.minimarketplace.dto.request.RegisterRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests for AuthController.
 * Tests complete request-response flow with real Spring context.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AuthControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("POST /api/v1/auth/register - Success with valid data")
    void registerUser_Success() throws Exception {
        // Arrange
        RegisterRequest request = RegisterRequest.builder()
                .fullName("Test User")
                .email("testuser@test.com")
                .password("password123")
                .role("BUYER")
                .build();

        // Act & Assert
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(201))
                .andExpect(jsonPath("$.message").value("User registered successfully"))
                .andExpect(jsonPath("$.data.email").value("testuser@test.com"))
                .andExpect(jsonPath("$.data.fullName").value("Test User"));
    }

    @Test
    @DisplayName("POST /api/v1/auth/register - Validation error with invalid email")
    void registerUser_ValidationError() throws Exception {
        // Arrange
        RegisterRequest request = RegisterRequest.builder()
                .fullName("Test User")
                .email("invalid-email")  // Invalid email format
                .password("password123")
                .role("BUYER")
                .build();

        // Act & Assert
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation failed"));
    }

    @Test
    @DisplayName("POST /api/v1/auth/register - Conflict with duplicate email")
    void registerUser_DuplicateEmail() throws Exception {
        // Arrange - First registration
        RegisterRequest request1 = RegisterRequest.builder()
                .fullName("First User")
                .email("duplicate@test.com")
                .password("password123")
                .role("BUYER")
                .build();

        mockMvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request1)));

        // Act & Assert - Second registration with same email
        RegisterRequest request2 = RegisterRequest.builder()
                .fullName("Second User")
                .email("duplicate@test.com")  // Same email
                .password("password456")
                .role("SELLER")
                .build();

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request2)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").exists());
    }
}
