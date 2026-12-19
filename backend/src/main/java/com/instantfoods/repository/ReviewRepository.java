package com.instantfoods.repository;

import com.instantfoods.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    boolean existsByCustomerIdAndOrderId(Long customerId, Long orderId);

    @EntityGraph(attributePaths = {"customer", "restaurant", "foodItem"})
    Page<Review> findByRestaurantIdAndApprovedTrueOrderByCreatedAtDesc(Long restaurantId, Pageable pageable);

    @EntityGraph(attributePaths = {"customer", "restaurant", "foodItem"})
    Page<Review> findAllByOrderByCreatedAtDesc(Pageable pageable);

    @EntityGraph(attributePaths = {"customer", "restaurant"})
    Optional<Review> findWithDetailsById(Long id);

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.restaurant.id = :restaurantId AND r.approved = true")
    Double calculateAverageRatingForRestaurant(@Param("restaurantId") Long restaurantId);

    long countByRestaurantIdAndApprovedTrue(Long restaurantId);
}
