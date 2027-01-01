package com.backend.account_management_system.service;


import java.util.UUID;

import com.backend.account_management_system.model.dto.auth.AuthResponse;
import com.backend.account_management_system.model.dto.auth.LoginAccountRequest;
import com.backend.account_management_system.model.dto.auth.RefreshTokenRequest;
import com.backend.account_management_system.model.dto.auth.RegisterAccountRequest;

public interface AuthService {
    void register(RegisterAccountRequest request);
    AuthResponse login(LoginAccountRequest request);
    AuthResponse refresh(RefreshTokenRequest request);
    void logout(UUID accountId, String sid);
    void logoutAll(UUID accountId);
}
