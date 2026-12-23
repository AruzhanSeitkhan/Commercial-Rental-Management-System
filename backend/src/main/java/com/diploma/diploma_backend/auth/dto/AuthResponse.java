package com.diploma.diploma_backend.auth.dto;

import com.diploma.diploma_backend.user.dto.UserResponse;

public record AuthResponse(
        String token,
        String tokenType,
        UserResponse user
) {
}
