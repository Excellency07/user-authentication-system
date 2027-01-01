package com.backend.account_management_system.model.dto;

import java.time.Instant;

public record ErrorResponseDto(
    Instant timestamp,
    int status,
    String error,
    Object description) {
}
