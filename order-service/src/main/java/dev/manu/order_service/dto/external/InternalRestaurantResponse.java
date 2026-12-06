package dev.manu.order_service.dto.external;

import dev.manu.order_service.enums.RestaurantStatus;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record InternalRestaurantResponse(
        UUID id,
        String name,
        String address,
        String phone,
        UUID ownerId,
        RestaurantStatus status,
        List<MenuItemSnapshot> menu
) {
    public record MenuItemSnapshot(
            UUID id,
            String name,
            BigDecimal price,
            boolean available
    ){}
}
