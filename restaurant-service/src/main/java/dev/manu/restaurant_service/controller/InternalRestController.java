package dev.manu.restaurant_service.controller;

import dev.manu.restaurant_service.dto.internal.InternalRestaurantResponse;
import dev.manu.restaurant_service.service.RestaurantService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/internal/restaurants")
@AllArgsConstructor
public class InternalRestController {
    private final RestaurantService restaurantService;

    @GetMapping("/{id}")
    public InternalRestaurantResponse getRestaurant(@PathVariable UUID id){
        return restaurantService.getInternal(id);
    }
}
