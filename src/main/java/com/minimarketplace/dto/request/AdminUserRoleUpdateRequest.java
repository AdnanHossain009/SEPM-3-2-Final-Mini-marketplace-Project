package com.minimarketplace.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for admin updating user roles.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminUserRoleUpdateRequest {

    @NotBlank(message = "Role name is required")
    private String roleName; // "ADMIN", "SELLER", or "BUYER"
}
