package com.diploma.diploma_backend.user.dto;

import com.diploma.diploma_backend.user.Role;
import jakarta.validation.constraints.NotNull;

public record UpdateUserRoleRequest(
        @NotNull(message = "Role is required")
        Role role
) {
}
