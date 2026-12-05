package dev.manu.gateway.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class AccountStatusCache {

    private record Entry(String status, Instant checkedAt) {
    }
    private final Map<UUID, Entry> cache = new ConcurrentHashMap<>();

    private final long ttlMs;

    public AccountStatusCache(@Value("${app.status-cache.ttl-ms:30000}") long ttlMs) {
        this.ttlMs = ttlMs;
    }

    public Optional<String> get(UUID userId) {
        Entry entry = cache.get(userId);
        if (entry == null) {
            return Optional.empty();
        }

        if (Instant.now().isAfter(entry.checkedAt().plusMillis(ttlMs))) {
            cache.remove(userId, entry);
            return Optional.empty();
        }
        return Optional.of(entry.status);
    }

    public void put(UUID userId, String status) {
        if (cache.size() >= 10_000) {
            cache.clear();
        }
        cache.put(userId, new Entry(status, Instant.now()));
    }
}
