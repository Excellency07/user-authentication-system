package com.backend.account_management_system.service;


import java.util.UUID;

import com.backend.account_management_system.model.dto.account.AccountResponse;
import com.backend.account_management_system.model.dto.account.UpdateAccountRequest;
import com.backend.account_management_system.model.dto.account.UpdatePasswordRequest;

public interface AccountService {
    AccountResponse getAccountById(UUID accountId);
    AccountResponse updateAccount(UUID accountId, UpdateAccountRequest request);
    void updatePassword(UUID accountId, UpdatePasswordRequest request);
    void deleteAccount(UUID accountId);
}
