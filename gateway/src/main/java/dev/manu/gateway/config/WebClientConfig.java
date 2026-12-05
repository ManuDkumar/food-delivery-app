package dev.manu.gateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Bean
    public WebClient userWebClient(@Value("${app.services.user.base-url}")  String userBaseUrl) {
        return WebClient
                .builder()
                .baseUrl(userBaseUrl)
                .build();
    }
}
