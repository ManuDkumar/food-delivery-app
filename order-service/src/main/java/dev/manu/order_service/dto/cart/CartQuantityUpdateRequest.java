package dev.manu.order_service.dto.cart;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CartQuantityUpdateRequest(
        @NotNull
        @Min(1)@Max(100)
        Integer quantity
) {
}
