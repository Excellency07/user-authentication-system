package com.backend.account_management_system.service.impl;

import com.backend.account_management_system.dao.entity.Account;
import com.backend.account_management_system.dao.repository.AccountRepository;
import com.backend.account_management_system.exception.AppAccountNotFoundException;
import com.backend.account_management_system.exception.InvalidPasswordException;
import com.backend.account_management_system.model.dto.account.AccountResponse;
import com.backend.account_management_system.model.dto.account.UpdateAccountRequest;
import com.backend.account_management_system.model.dto.account.UpdatePasswordRequest;
import com.backend.account_management_system.model.mapper.AccountMapper;
import com.backend.account_management_system.service.AccountService;
import com.backend.account_management_system.service.SessionService;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;
    private final AccountMapper accountMapper;
    private final SessionService sessionService;

    @Transactional(readOnly = true)
    @Override
    public AccountResponse getAccountById(UUID accountId) {
        Account account = findAccountById(accountId);
        return accountMapper.toDto(account);
    }

    private Account findAccountById(UUID accountId) {
        return accountRepository
            .findById(accountId)
            .orElseThrow(() ->
                new AppAccountNotFoundException("Account not found")
            );
    }

    @Transactional
    @Override
    public AccountResponse updateAccount(
        UUID accountId,
        UpdateAccountRequest request
    ) {
        Account account = findAccountById(accountId);
        Assert.notNull(request, "Update Account Request must not be null");
        String newName = request.name();
        Assert.hasText(newName, "Name must not be blank");
        account.setName(newName);
        accountRepository.save(account);
        return accountMapper.toDto(account);
    }

    @Transactional
    @Override
    public void updatePassword(UUID accountId, UpdatePasswordRequest request) {
        Account account = findAccountById(accountId);
        Assert.notNull(request, "Update Password Request must not be null");
        Assert.hasText(request.oldPassword(), "Old password can not be blank");
        Assert.hasText(request.newPassword(), "New password must not be blank");
        if (
            passwordEncoder.matches(
                request.oldPassword(),
                account.getPassword()
            )
        ) {
            account.setPassword(passwordEncoder.encode(request.newPassword()));
            sessionService.endAll(accountId);
            return;
        }
        throw new InvalidPasswordException("Old password is not correct");
    }

    @Transactional
    @Override
    public void deleteAccount(UUID accountId) {
        Account account = findAccountById(accountId);
        accountRepository.delete(account);
        sessionService.endAll(accountId);
    }
}
