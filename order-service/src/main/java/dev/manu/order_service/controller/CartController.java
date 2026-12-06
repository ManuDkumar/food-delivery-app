package dev.manu.order_service.controller;

import dev.manu.order_service.dto.cart.CartItemRequest;
import dev.manu.order_service.dto.cart.CartQuantityUpdateRequest;
import dev.manu.order_service.dto.cart.CartResponse;
import dev.manu.order_service.service.CartService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/cart")
@AllArgsConstructor
public class CartController {
    private final CartService cartService;

    @GetMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public CartResponse getCart() {
        return cartService.getCart();
    }

    @PostMapping("/items")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<CartResponse> addItemToCart(
           @Valid @RequestBody CartItemRequest request ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(cartService.addItemToCart(request));
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @PatchMapping("/items/{itemId}")
    public CartResponse updateCart(
            @PathVariable UUID itemId, @Valid @RequestBody CartQuantityUpdateRequest request ) {
        return cartService.updateItemQuantity(itemId, request);
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @DeleteMapping("/items/{itemId}")
    public CartResponse deleteCartItem( @PathVariable UUID itemId) {
        return cartService.removeItemFromCart(itemId);
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @DeleteMapping("/items")
    public ResponseEntity<Void> clearCart() {
        cartService.clearCart();
        return ResponseEntity.noContent().build();
    }
}
