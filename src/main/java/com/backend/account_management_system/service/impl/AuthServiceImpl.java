package com.backend.account_management_system.service.impl;

import com.backend.account_management_system.dao.entity.Account;
import com.backend.account_management_system.dao.repository.AccountRepository;
import com.backend.account_management_system.exception.AppAccountNotFoundException;
import com.backend.account_management_system.exception.DuplicateEmailException;
import com.backend.account_management_system.exception.InvalidRefreshTokenException;
import com.backend.account_management_system.model.dto.auth.AuthResponse;
import com.backend.account_management_system.model.dto.auth.LoginAccountRequest;
import com.backend.account_management_system.model.dto.auth.RefreshTokenRequest;
import com.backend.account_management_system.model.dto.auth.RegisterAccountRequest;
import com.backend.account_management_system.security.AccountDetails;
import com.backend.account_management_system.service.AuthService;
import com.backend.account_management_system.service.RefreshTokenService;
import com.backend.account_management_system.service.SessionService;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AccountRepository accountRepository;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final SessionService sessionService;

    @Value("${jwt.access-token-duration}")
    private long accesTokenDuration;

    @Override
    public void register(RegisterAccountRequest request) {
        Assert.notNull(request, "Register Account Request must not be null");

        Assert.hasText(request.name().trim(), "Name must not be blank");
        String name = request.name().trim();

        Assert.hasText(request.email().trim(), "Email must not be blank");
        String email = request.email().trim();

        Assert.hasText(request.password().trim(), "Password must not be blank");
        String password = passwordEncoder.encode(request.password().trim());

        if (
            accountRepository.existsByEmail(email)
        ) throw new DuplicateEmailException("Email already exists");

        Account newAccount = new Account(name, email, password);
        accountRepository.save(newAccount);
    }

    @Override
    public AuthResponse login(LoginAccountRequest request) {
        Assert.notNull(request, "Register Account Request must not be null");

        Assert.hasText(request.email().trim(), "Email must not be blank");
        Assert.hasText(request.password().trim(), "Password must not be blank");
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                request.email().trim(),
                request.password().trim()
            )
        );

        AccountDetails accountDetails =
            (AccountDetails) authentication.getPrincipal();
        Account account = getAccountById(accountDetails.getId());

        String sid = UUID.randomUUID().toString();
        sessionService.start(account.getId(), sid);
        return generateTokens(account, sid);
    }

    @Override
    public AuthResponse refresh(RefreshTokenRequest request) {
        Assert.notNull(request, "Refresh Token Request must not be null");
        String refreshToken = request.refreshToken();

        Assert.hasText(refreshToken, "Refresh token must not be blank");
        String[] components = refreshTokenService.validateToken(refreshToken);
        UUID accountId = UUID.fromString(components[0]);
        String sid = components[1];
        if (!sessionService.isActive(accountId, sid)) {
            throw new InvalidRefreshTokenException("Session has been logged out");
        }
        Account account = getAccountById(accountId);
        sessionService.extend(accountId);
        return generateTokens(account, sid);
    }

    private Account getAccountById(UUID accountId) {
        return accountRepository
            .findById(accountId)
            .orElseThrow(() ->
                new AppAccountNotFoundException("Account not found")
            );
    }

    private AuthResponse generateTokens(Account account, String sid) {
        String jti = UUID.randomUUID().toString();
        String accessToken = jwtService.generateToken(account, jti, sid);
        String refreshToken = refreshTokenService.generateToken(account.getId(), jti, sid);
        return new AuthResponse(accessToken, refreshToken, "Bearer", accesTokenDuration);
    }

	@Override
	public void logout(UUID accountId, String sid) {
	    sessionService.end(accountId, sid);
	}

	@Override
	public void logoutAll(UUID accountId) {
	    sessionService.endAll(accountId);
	}
}
