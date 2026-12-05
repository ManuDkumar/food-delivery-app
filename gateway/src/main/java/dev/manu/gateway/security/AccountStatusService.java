package dev.manu.gateway.security;

import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Component
public class AccountStatusService {
    private final AccountStatusClient client;
    private final AccountStatusCache cache;

    public AccountStatusService(AccountStatusClient client, AccountStatusCache cache) {
        this.client = client;
        this.cache = cache;
    }

    public Mono<String> statusOf(UUID userId, String token) {
        return Mono.justOrEmpty(cache.get(userId))
                .switchIfEmpty(client.fetchStatus(token)
                        .doOnNext(status -> cache.put(userId, status)));
    }
}
