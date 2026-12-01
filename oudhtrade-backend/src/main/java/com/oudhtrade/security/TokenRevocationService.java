package com.oudhtrade.security;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class TokenRevocationService {

    private final Map<String, Instant> revokedTokens = new ConcurrentHashMap<>();

    public void revokeToken(String token, Instant expiresAt) {
        if (token != null && !token.isBlank()) {
            revokedTokens.put(token, expiresAt != null ? expiresAt : Instant.now().plusSeconds(3600));
            Instant now = Instant.now();
            revokedTokens.entrySet().removeIf(entry -> entry.getValue().isBefore(now));
        }
    }

    public boolean isRevoked(String token) {
        Instant expiresAt = revokedTokens.get(token);
        if (expiresAt == null) {
            return false;
        }
        if (expiresAt.isBefore(Instant.now())) {
            revokedTokens.remove(token);
            return false;
        }
        return true;
    }
}
