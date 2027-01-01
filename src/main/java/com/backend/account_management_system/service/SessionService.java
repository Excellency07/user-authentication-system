package com.backend.account_management_system.service;

import java.util.UUID;

public interface SessionService {
    void start(UUID accountId, String sid);
    void extend(UUID accountId);
    boolean isActive(UUID accountId, String sid);
    void end(UUID accountId, String sid);
    void endAll(UUID accountId);
    String key(UUID accountId);

}
