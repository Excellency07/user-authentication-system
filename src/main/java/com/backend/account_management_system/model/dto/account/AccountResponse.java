package com.backend.account_management_system.model.dto.account;

import java.time.Instant;

import com.backend.account_management_system.model.enums.AccountRole;

public record AccountResponse(
    String name,
    String email,
    AccountRole role,
    Instant createdAt) {


}
