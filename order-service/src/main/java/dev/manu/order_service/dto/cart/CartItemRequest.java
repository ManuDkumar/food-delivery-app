package dev.manu.order_service.dto.cart;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CartItemRequest(
        @NotNull
        UUID menuItemId,

        @NotNull
        @Min(1)
        @Max(100)
        Integer quantity
) {
}
