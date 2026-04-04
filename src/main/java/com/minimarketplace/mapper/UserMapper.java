package com.minimarketplace.mapper;

import com.minimarketplace.dto.response.UserResponse;
import com.minimarketplace.entity.Role;
import com.minimarketplace.entity.User;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

/**
 * Mapper for User entity to DTOs.
 * Implements DTO pattern for entity-DTO conversion.
 */
@Component
public class UserMapper {

    /**
     * Convert User entity to UserResponse DTO.
     */
    public UserResponse toResponse(User user) {
        if (user == null) {
            return null;
        }

        return UserResponse.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .enabled(user.getEnabled())
                .roles(user.getRoles().stream()
                        .map(role -> role.getName().name())
                        .collect(Collectors.toSet()))
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}
