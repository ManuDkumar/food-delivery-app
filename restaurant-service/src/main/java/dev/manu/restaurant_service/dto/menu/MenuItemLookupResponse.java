package dev.manu.restaurant_service.dto.menu;

import java.math.BigDecimal;
import java.util.UUID;

public record MenuItemLookupResponse(
        UUID id,
        UUID restaurantId,
        String name,
        BigDecimal price,
        boolean available,
        boolean active
) {
}
