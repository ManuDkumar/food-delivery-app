package dev.manu.order_service.dto.cart;

import java.math.BigDecimal;
import java.util.UUID;

public record CartItemResponse(
        UUID itemId,
        String itemName,
        BigDecimal price,
        int quantity,
        BigDecimal lineTotal
) {
}
