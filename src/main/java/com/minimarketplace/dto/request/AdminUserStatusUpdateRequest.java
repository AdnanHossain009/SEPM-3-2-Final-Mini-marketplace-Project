package com.minimarketplace.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for admin updating user status (enabled/disabled).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminUserStatusUpdateRequest {

    @NotNull(message = "Enabled status is required")
    private Boolean enabled;
}
