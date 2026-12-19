package com.instantfoods.repository;

import com.instantfoods.entity.Orders;
import com.instantfoods.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface OrdersRepository extends JpaRepository<Orders, Long> {

    @EntityGraph(attributePaths = {"customer", "restaurant", "restaurant.owner", "items", "items.foodItem", "payment", "delivery", "delivery.deliveryPartner", "delivery.deliveryPartner.user"})
    Optional<Orders> findDetailedById(Long id);

    @EntityGraph(attributePaths = {"customer", "restaurant", "items", "delivery", "delivery.deliveryPartner", "delivery.deliveryPartner.user"})
    Page<Orders> findByCustomerIdOrderByCreatedAtDesc(Long customerId, Pageable pageable);

    @EntityGraph(attributePaths = {"customer", "restaurant", "items", "delivery", "delivery.deliveryPartner", "delivery.deliveryPartner.user"})
    Page<Orders> findByRestaurantIdOrderByCreatedAtDesc(Long restaurantId, Pageable pageable);

    @EntityGraph(attributePaths = {"customer", "restaurant", "items", "delivery", "delivery.deliveryPartner", "delivery.deliveryPartner.user"})
    Page<Orders> findByRestaurantIdAndStatusOrderByCreatedAtDesc(Long restaurantId, OrderStatus status, Pageable pageable);

    @EntityGraph(attributePaths = {"customer", "restaurant", "items", "delivery", "delivery.deliveryPartner", "delivery.deliveryPartner.user"})
    Page<Orders> findAllByOrderByCreatedAtDesc(Pageable pageable);

    long countByStatus(OrderStatus status);

    long countByRestaurantId(Long restaurantId);

    long countByRestaurantIdAndStatus(Long restaurantId, OrderStatus status);

    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Orders o WHERE o.status = :status")
    BigDecimal sumTotalAmountByStatus(@Param("status") OrderStatus status);

    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Orders o WHERE o.restaurant.id = :restaurantId AND o.status = :status AND o.createdAt >= :since")
    BigDecimal sumRestaurantRevenueSince(@Param("restaurantId") Long restaurantId, @Param("status") OrderStatus status, @Param("since") LocalDateTime since);

    List<Orders> findByCreatedAtGreaterThanEqualOrderByCreatedAtAsc(LocalDateTime since);

    @Query("""
        SELECT oi.foodItem.id, oi.foodNameSnapshot, SUM(oi.quantity), SUM(oi.totalPrice)
        FROM OrderItem oi
        JOIN oi.order o
        WHERE (:restaurantId IS NULL OR o.restaurant.id = :restaurantId)
          AND o.status <> com.instantfoods.enums.OrderStatus.CANCELLED
          AND o.status <> com.instantfoods.enums.OrderStatus.REJECTED
        GROUP BY oi.foodItem.id, oi.foodNameSnapshot
        ORDER BY SUM(oi.quantity) DESC
        """)
    List<Object[]> findTopFoodItems(@Param("restaurantId") Long restaurantId, Pageable pageable);

    @Query("""
        SELECT o.restaurant.id, o.restaurant.name, COUNT(o.id), COALESCE(SUM(o.totalAmount), 0), o.restaurant.averageRating
        FROM Orders o
        WHERE o.status = com.instantfoods.enums.OrderStatus.DELIVERED
        GROUP BY o.restaurant.id, o.restaurant.name, o.restaurant.averageRating
        ORDER BY COUNT(o.id) DESC
        """)
    List<Object[]> findTopRestaurants(Pageable pageable);
}
