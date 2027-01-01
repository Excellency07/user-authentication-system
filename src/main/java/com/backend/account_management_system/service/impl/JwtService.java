package com.backend.account_management_system.service.impl;

import java.time.Instant;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import com.backend.account_management_system.dao.entity.Account;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class JwtService {

    @Value("${jwt.access-token-duration}")
    private long accesTokenDuration;
    private final JwtEncoder jwtEncoder;

    public String generateToken(Account account, String jti, String sid) {
        Instant currentTime = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
            .issuer("account-management-system")
            .subject(account.getId().toString())
            .issuedAt(currentTime)
            .expiresAt(currentTime.plusSeconds(accesTokenDuration))
            .id(jti)
            .claim("sid", sid)
            .claim("roles", List.of(account.getRole().name()))
            .build();

        return jwtEncoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
    }

}
