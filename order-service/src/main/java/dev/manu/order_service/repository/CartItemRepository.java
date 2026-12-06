package dev.manu.order_service.repository;

import dev.manu.order_service.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, UUID> {
    List<CartItem> findByUserIdOrderByCreatedAtAsc(UUID userId);
    Optional<CartItem> findByUserIdAndMenuItemId(UUID userId, UUID menuItemId);
    void deleteByUserId(UUID userId);
}
