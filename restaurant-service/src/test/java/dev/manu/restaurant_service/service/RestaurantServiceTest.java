package dev.manu.restaurant_service.service;

import dev.manu.restaurant_service.dto.internal.InternalRestaurantResponse;
import dev.manu.restaurant_service.dto.menu.MenuItemResponse;
import dev.manu.restaurant_service.dto.restaurant.AdminRestaurantResponse;
import dev.manu.restaurant_service.dto.restaurant.RestaurantCreateRequest;
import dev.manu.restaurant_service.entity.Restaurant;
import dev.manu.restaurant_service.enums.RestaurantStatus;
import dev.manu.restaurant_service.repository.RestaurantRepository;
import dev.manu.restaurant_service.security.CurrentUser;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class RestaurantServiceTest {

    @Mock private RestaurantRepository restaurantRepository;
    @Mock private MenuItemService menuItemService;
    @InjectMocks private RestaurantService restaurantService;

    @AfterEach
    void clear() {
        SecurityContextHolder.clearContext();
    }

    private void loginAs(UUID userId, String name, String email, String role) {
        CurrentUser principal = new CurrentUser(userId, email, name, role);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, List.of())
        );
    }

    private Restaurant restaurant(RestaurantStatus status, String ownerName) {
        return Restaurant.builder()
                .id(UUID.randomUUID())
                .name("Test Restaurant")
                .description("desc")
                .address("Test street 1")
                .phone("9876543210")
                .ownerId(UUID.randomUUID())
                .ownerName(ownerName)
                .ownerEmail("owner@test.com")
                .ownerPhone("9876500004")
                .status(status)
                .build();

    }

    @Test
    void createRestaurant_snapshotsOwnerNameAndEmailFromToken() {
        UUID ownerId = UUID.randomUUID();
        loginAs(ownerId, "OwnerTwo", "owner2@test.com", "RESTAURANT_OWNER");

        when(restaurantRepository.saveAndFlush(any(Restaurant.class))).thenAnswer(
                inv -> inv.getArgument(0)
        );

        restaurantService.createRestaurant(new RestaurantCreateRequest("probe Kitchen", "desc"
        ,"Probe Street 1", "9876543210"));

        ArgumentCaptor<Restaurant> captor = ArgumentCaptor.forClass(Restaurant.class);

        verify(restaurantRepository).saveAndFlush(captor.capture());
        Restaurant saved = captor.getValue();

        assertThat(saved.getOwnerId()).isEqualTo(ownerId);
        assertThat(saved.getOwnerName()).isEqualTo("OwnerTwo");
        assertThat(saved.getOwnerEmail()).isEqualTo("owner2@test.com");
        assertThat(saved.getOwnerPhone()).isNull();
        assertThat(saved.getStatus()).isEqualTo(RestaurantStatus.CLOSED);
    }

    @Test
    void getAllForAdmin_includesRemovedRowsAndOwnerFields() {

        Restaurant closed = restaurant(RestaurantStatus.CLOSED, "OwnerTwo");
        Restaurant removed = restaurant(RestaurantStatus.REMOVED, "HotelSpice");

        when(restaurantRepository.findAll()).thenReturn(List.of(closed, removed));

        List<AdminRestaurantResponse> result = restaurantService.getAllForAdmin();

        assertThat(result.size()).isEqualTo(2);

        assertThat(result.get(0).ownerName()).isEqualTo("OwnerTwo");
        assertThat(result.get(0).ownerEmail()).isEqualTo("owner@test.com");
        assertThat(result.get(1).ownerName()).isEqualTo("HotelSpice");
    }

    @Test
    void getInternal_returnsActiveMenuOnly() {
        Restaurant closed = restaurant(RestaurantStatus.CLOSED, "OwnerTwo");
        MenuItemResponse item = new MenuItemResponse(UUID.randomUUID(), "Paneer Tikka", "desc",
                new BigDecimal("149.00"), true, true, new Date(), new Date());

        when(restaurantRepository.findById(closed.getId())).thenReturn(Optional.of(closed));
        when(menuItemService.getActiveMenuItems(closed)).thenReturn(List.of(item));

        InternalRestaurantResponse response = restaurantService.getInternal(closed.getId());

        assertThat(response.menu().size()).isEqualTo(1);
        assertThat(response.menu().get(0).name()).isEqualTo("Paneer Tikka");
    }

    @Test
    void getInternal_unknownRestaurant_throws404() {
        UUID id = UUID.randomUUID();

        when(restaurantRepository.findById(id)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> restaurantService.getInternal(id)
        );
        assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void getInternal_removedRestaurant_returnsRemovedInsteadOfConflict() {
        Restaurant removed = restaurant(RestaurantStatus.REMOVED, "HotelSpice");

        when(restaurantRepository.findById(removed.getId())).thenReturn(Optional.of(removed));
        when(menuItemService.getActiveMenuItems(removed)).thenReturn(List.of());

        InternalRestaurantResponse response = restaurantService.getInternal(removed.getId());

        assertThat(response.status()).isEqualTo(RestaurantStatus.REMOVED);
        assertThat(response.ownerId()).isEqualTo(removed.getOwnerId());
    }
}
