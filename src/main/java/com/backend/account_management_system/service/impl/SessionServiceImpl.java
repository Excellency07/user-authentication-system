package com.backend.account_management_system.service.impl;

import com.backend.account_management_system.service.SessionService;
import java.time.Duration;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SessionServiceImpl implements SessionService {

    private static final Duration SESSION_TTL = Duration.ofDays(1);
    private final StringRedisTemplate stringRedisTemplate;

    @Override
    public void start(UUID accountId, String sid) {
        stringRedisTemplate.opsForSet().add(key(accountId), sid);
        extend(accountId);
    }

    @Override
    public void extend(UUID accountId) {
        stringRedisTemplate.expire(key(accountId), SESSION_TTL);
    }

    @Override
    public boolean isActive(UUID accountId, String sid) {
        return Boolean.TRUE.equals(stringRedisTemplate.opsForSet().isMember(key(accountId), sid));
    }

    @Override
    public void end(UUID accountId, String sid) {
        stringRedisTemplate.opsForSet().remove(key(accountId), sid);
    }

    @Override
    public void endAll(UUID accountId) {
        stringRedisTemplate.delete(key(accountId));
    }

    @Override
    public String key(UUID accountId) {
        return "sessions:" + accountId;
    }
}
