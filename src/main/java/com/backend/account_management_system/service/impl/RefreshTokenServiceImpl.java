package com.backend.account_management_system.service.impl;

import com.backend.account_management_system.exception.InvalidRefreshTokenException;
import com.backend.account_management_system.service.RefreshTokenService;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private final StringRedisTemplate stringRedisTemplate;
    private final SecureRandom secureRandom = new SecureRandom();

    @Override
    public String generateToken(UUID accountId, String jti, String sid) {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);

        String refreshToken = Base64.getUrlEncoder()
            .withoutPadding()
            .encodeToString(bytes);
        String hashedRefreshToken = hashValue(refreshToken);

        stringRedisTemplate
            .opsForValue()
            .set(
                "refresh-token:" + hashedRefreshToken,
                accountId.toString() + ":" + sid + ":" + jti,
                Duration.ofDays(1)
            );

        return refreshToken;
    }

    @Override
    public String[] validateToken(String token) {
        String hashedRefreshToken = hashValue(token);
        String value = stringRedisTemplate
            .opsForValue()
            .getAndDelete("refresh-token:" + hashedRefreshToken);
        if (value == null) {
            throw new InvalidRefreshTokenException("Refresh token is not valid");
        }
        String[] components = value.split(":", 3);
        if (components.length != 3) {
            throw new InvalidRefreshTokenException("Refresh token is not valid");
        }

        return components;
    }

    private String hashValue(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            return HexFormat.of().formatHex(
                digest.digest(token.getBytes(StandardCharsets.UTF_8))
            );
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
