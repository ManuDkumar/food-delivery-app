package dev.manu.order_service.repository;

import dev.manu.order_service.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface OrderRepository extends JpaRepository<Order, UUID> {

    Page<Order> findByCustomerId(UUID customerId, Pageable pageable);

    Page<Order> findByRestaurantOwnerId(UUID restaurantOwnerId, Pageable pageable);

    Optional<Order> findByIdAndCustomerId(UUID id, UUID customerId);
}
