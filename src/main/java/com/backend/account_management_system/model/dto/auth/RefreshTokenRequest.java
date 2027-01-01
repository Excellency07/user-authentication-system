package com.backend.account_management_system.model.dto.auth;

import jakarta.validation.constraints.NotBlank;

public record RefreshTokenRequest(
    @NotBlank(message = "Refresh Token must not be blank")
    String refreshToken) {
}
