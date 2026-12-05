package dev.manu.restaurant_service.controller;

import dev.manu.restaurant_service.dto.restaurant.AdminRestaurantResponse;
import dev.manu.restaurant_service.service.RestaurantService;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/restaurants")
@AllArgsConstructor
public class AdminRestaurantController {
    private final RestaurantService restaurantService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<AdminRestaurantResponse> getAllRestaurants(){
        return restaurantService.getAllForAdmin();
    }
}
