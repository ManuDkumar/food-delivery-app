package dev.manu.order_service.service;

import dev.manu.order_service.client.RestaurantClient;
import dev.manu.order_service.dto.cart.CartItemRequest;
import dev.manu.order_service.dto.cart.CartItemResponse;
import dev.manu.order_service.dto.cart.CartQuantityUpdateRequest;
import dev.manu.order_service.dto.cart.CartResponse;
import dev.manu.order_service.dto.external.InternalRestaurantResponse;
import dev.manu.order_service.dto.external.MenuItemLookupResponse;
import dev.manu.order_service.entity.CartItem;
import dev.manu.order_service.repository.CartItemRepository;
import dev.manu.order_service.security.CurrentUser;
import lombok.AllArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class CartService {
    private final CartItemRepository cartItemRepository;
    private final RestaurantClient restaurantClient;

    @Transactional(readOnly = true)
    public CartResponse getCart() {
        return toCartResponse(
                cartItemRepository.findByUserIdOrderByCreatedAtAsc(CurrentUser.get().userId())
        );
    }

    @Transactional
    public CartResponse addItemToCart(CartItemRequest request) {
        CurrentUser me =  CurrentUser.get();

        MenuItemLookupResponse item = restaurantClient.getMenuItem(request.menuItemId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Menu item not found"));

        if (!item.active()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Menu item not active");
        }

        if (!item.available()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Menu item not available");
        }

        List<CartItem> cart = cartItemRepository.findByUserIdOrderByCreatedAtAsc(me.userId());

        Optional<CartItem> existing = cart.stream()
                .filter(ci -> ci.getMenuItemId().equals(request.menuItemId()))
                .findFirst();

        if (existing.isPresent()) {
            CartItem cartItem = existing.get();
            int newQuantity = cartItem.getQuantity() + request.quantity();

            if (newQuantity > 100) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantity exceeded, maximum quantity is 100");
            }
            cartItem.setQuantity(newQuantity);
            cartItemRepository.save(cartItem);
            return toCartResponse(cart);
        }

        for (CartItem cartItem : cart) {
            if (!cartItem.getRestaurantId().equals(item.restaurantId())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Cart has item from different restaurant. clear it first");
            }

        }
        CartItem fresh = CartItem.builder()
                .userId(me.userId())
                .restaurantId(item.restaurantId())
                .menuItemId(item.id())
                .quantity(request.quantity())
                .build();
        try {
            cartItemRepository.saveAndFlush(fresh);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cart item already exists");
        }

        cart.add(fresh);
        return toCartResponse(cart);
    }

    @Transactional
    public CartResponse updateItemQuantity(UUID itemId, CartQuantityUpdateRequest request) {
        UUID userId = CurrentUser.get().userId();

        CartItem cartItem = cartItemRepository.findById(itemId)
                .filter(ci -> ci.getUserId().equals(userId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cart item not found"));
        cartItem.setQuantity(request.quantity());
        cartItemRepository.save(cartItem);

        return toCartResponse(cartItemRepository.findByUserIdOrderByCreatedAtAsc(userId));
    }

    @Transactional
    public CartResponse removeItemFromCart(UUID itemId) {
        UUID userId = CurrentUser.get().userId();

        CartItem cartItem = cartItemRepository.findById(itemId)
                .filter(ci -> ci.getUserId().equals(userId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cart item not found"));

        cartItemRepository.delete(cartItem);
        return toCartResponse(cartItemRepository.findByUserIdOrderByCreatedAtAsc(userId));
    }

    @Transactional
    public void clearCart() {
        cartItemRepository.deleteByUserId(CurrentUser.get().userId());
    }

    private CartResponse toCartResponse(List<CartItem> cart) {
        if (cart.isEmpty()) {
            return new CartResponse(List.of(), BigDecimal.ZERO);
        }
        InternalRestaurantResponse restaurant = restaurantClient
                .getRestaurant(cart.get(0).getRestaurantId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.CONFLICT, "Restaurant is not available at this time"
                ));

        Map<UUID, InternalRestaurantResponse.MenuItemSnapshot> menu = restaurant.menu()
                .stream().collect(Collectors.toMap(
                        InternalRestaurantResponse.MenuItemSnapshot::id, Function.identity()
                ));

        List<CartItemResponse> items = cart.stream()
                .map(cartItem -> {
                    InternalRestaurantResponse.MenuItemSnapshot menuItem = menu.get(cartItem.getMenuItemId());
                    if (menuItem == null || !menuItem.available()) {
                        return null;
                    }
                    BigDecimal lineTotal = menuItem.price().multiply(BigDecimal.valueOf(cartItem.getQuantity()));

                    return new CartItemResponse(
                            cartItem.getId(),
                            menuItem.name(),
                            menuItem.price(),
                            cartItem.getQuantity(),
                            lineTotal
                    );
                })
                .filter(Objects::nonNull)
                .toList();

        BigDecimal total = items.stream()
                .map(CartItemResponse::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new CartResponse(items, total);
    }
}
