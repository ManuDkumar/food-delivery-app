package dev.manu.restaurant_service.service;

import dev.manu.restaurant_service.dto.menu.MenuItemLookupResponse;
import dev.manu.restaurant_service.entity.MenuItem;
import dev.manu.restaurant_service.entity.Restaurant;
import dev.manu.restaurant_service.repository.MenuItemRepository;
import dev.manu.restaurant_service.repository.RestaurantRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class MenuItemServiceTest {
    @Mock private MenuItemRepository menuItemRepository;
    @Mock private RestaurantRepository restaurantRepository;
    @InjectMocks private MenuItemService menuItemService;

    private MenuItem item(boolean available, boolean active) {
        Restaurant restaurant = Restaurant.builder()
                .id(UUID.randomUUID())
                .name("R")
                .address("A")
                .ownerId(UUID.randomUUID())
                .build();

        return MenuItem.builder()
                .id(UUID.randomUUID())
                .name("Panner Tikka")
                .price(new BigDecimal("149.00"))
                .available(available)
                .active(active)
                .restaurant(restaurant)
                .build();
    }

    @Test
    void getMenuItemLookup_returnsRestaurantIdAndFlags() {
        MenuItem item = item(true, true);

        when(menuItemRepository.findById(item.getId())).thenReturn(Optional.of(item));

        MenuItemLookupResponse response = menuItemService.getMenuItemLookup(item.getId());

        assertThat(response.id()).isEqualTo(item.getId());
        assertThat(response.restaurantId()).isEqualTo(item.getRestaurant().getId());
        assertThat(response.name()).isEqualTo(item.getName());
        assertThat(response.price()).isEqualByComparingTo("149.00");
        assertThat(response.available()).isEqualTo(true);
        assertThat(response.active()).isEqualTo(true);
    }

    @Test
    void getMenuItemLookup_inactiveItem_stillReturnsIt() {
        MenuItem item = item(true, false);
        when(menuItemRepository.findById(item.getId())).thenReturn(Optional.of(item));
        MenuItemLookupResponse response = menuItemService.getMenuItemLookup(item.getId());
        assertThat(response.active()).isEqualTo(false);
    }

    @Test
    void getMenuItemLookup_unknownItem_throws404() {
        UUID itemId = UUID.randomUUID();
        when(menuItemRepository.findById(itemId)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> menuItemService.getMenuItemLookup(itemId)
        );
        assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}
