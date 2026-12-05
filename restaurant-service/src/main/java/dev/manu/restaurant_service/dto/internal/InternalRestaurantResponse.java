package dev.manu.restaurant_service.dto.internal;

import dev.manu.restaurant_service.dto.menu.MenuItemResponse;
import dev.manu.restaurant_service.enums.RestaurantStatus;

import java.util.List;
import java.util.UUID;

public record InternalRestaurantResponse(
        UUID id,
        String name,
        String address,
        String phone,
        UUID ownerId,
        RestaurantStatus status,
        List<MenuItemResponse> menu
) {
}
