package dev.manu.order_service.dto.external;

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
