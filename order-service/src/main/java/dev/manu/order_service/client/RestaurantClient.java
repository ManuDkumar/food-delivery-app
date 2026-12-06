package dev.manu.order_service.client;

import dev.manu.order_service.dto.external.InternalRestaurantResponse;
import dev.manu.order_service.dto.external.MenuItemLookupResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.UUID;

@Component
public class RestaurantClient {

    private final RestClient restClient;

    public RestaurantClient(@Value("${app.services.restaurant.base-url}") String baseUrl) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(2000);
        factory.setReadTimeout(3000);

        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(factory)
                .build();
    }

    public Optional<MenuItemLookupResponse> getMenuItem(UUID itemId){
        try {
            return Optional.ofNullable(restClient.get()
                    .uri("/api/v1/menu/{id}", itemId)
                    .retrieve()
                    .body(MenuItemLookupResponse.class));
        } catch (RestClientResponseException e) {
            if (e.getStatusCode().value() == 404) {
                return Optional.empty();
            }
            throw unavailable();
        } catch (RestClientException e) {
            throw unavailable();
        }
    }

    public Optional<InternalRestaurantResponse> getRestaurant(UUID restaurantId){
        try {
            return Optional.ofNullable(restClient.get()
                    .uri("/internal/restaurants/{id}", restaurantId)
                    .retrieve()
                    .body(InternalRestaurantResponse.class));
        } catch (RestClientResponseException e) {
            if (e.getStatusCode().value() == 404) {
                return Optional.empty();
            }
            throw unavailable();
        } catch (RestClientException e) {
            throw unavailable();
        }
    }


    private ResponseStatusException unavailable() {
        return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                "Restaurant service is unavailable, please try again.");
    }
}
