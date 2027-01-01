package com.backend.account_management_system.service;

import java.util.UUID;

public interface RefreshTokenService {
    String generateToken(UUID accountId, String jti, String sid);
    String[] validateToken(String token);
}
