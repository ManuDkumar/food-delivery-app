package dev.manu.gateway.security;

import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Component
public class AccountStatusClient {

    private final WebClient webClient;

    public AccountStatusClient(WebClient userWebClient) {
        this.webClient = userWebClient;
    }

    public Mono<String> fetchStatus(String token) {
        return webClient.get()
                .uri("/api/v1/user/status")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .exchangeToMono(response -> {
                    if(response.statusCode().is2xxSuccessful()){
                        return response.bodyToMono(AccountStatus.class).map(AccountStatus::status);
                    }
                    if (response.statusCode().value() == 404) {
                        return response.bodyToMono(Void.class).thenReturn("DELETED");
                    }
                    return response.createException().flatMap(Mono::error);
                })
                .timeout(Duration.ofSeconds(2));
    }

}
