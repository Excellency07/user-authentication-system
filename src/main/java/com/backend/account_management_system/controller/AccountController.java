package com.backend.account_management_system.controller;

import com.backend.account_management_system.model.dto.account.AccountResponse;
import com.backend.account_management_system.model.dto.account.UpdateAccountRequest;
import com.backend.account_management_system.model.dto.account.UpdatePasswordRequest;
import com.backend.account_management_system.service.AccountService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/account")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @GetMapping("/public-hello")
    public String hello()
    {
        return "Hello";
    }

    @GetMapping("/me")
    public ResponseEntity<AccountResponse> getAccount(@AuthenticationPrincipal Jwt jwt)
    {
        return ResponseEntity.ok(accountService.getAccountById(UUID.fromString(jwt.getSubject())));
    }

    @PatchMapping("/update")
    public ResponseEntity<AccountResponse> updateAccount(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody UpdateAccountRequest request) {
        return ResponseEntity.ok(accountService.updateAccount(UUID.fromString(jwt.getSubject()), request));
    }

    @PatchMapping("/reset-password")
    public ResponseEntity<Void> resetPassword(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody UpdatePasswordRequest request) {
        accountService.updatePassword(UUID.fromString(jwt.getSubject()), request);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @DeleteMapping("/delete")
    public ResponseEntity<Void> deleteAccount(@AuthenticationPrincipal Jwt jwt) {
        accountService.deleteAccount(UUID.fromString(jwt.getSubject()));
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
