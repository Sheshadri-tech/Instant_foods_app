package com.instantfoods.repository;

import com.instantfoods.entity.Restaurant;
import com.instantfoods.enums.ApprovalStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {

    @EntityGraph(attributePaths = {"owner"})
    Optional<Restaurant> findWithOwnerById(Long id);

    @EntityGraph(attributePaths = {"owner"})
    List<Restaurant> findByOwnerIdAndActiveTrueOrderByCreatedAtDesc(Long ownerId);

    long countByApprovalStatusAndActiveTrue(ApprovalStatus status);

    long countByActiveTrue();

    @Query("""
        SELECT r FROM Restaurant r
        JOIN FETCH r.owner
        WHERE r.active = true
          AND r.approvalStatus = :approvalStatus
          AND (:search IS NULL OR LOWER(r.name) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(r.cuisineType) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(r.city) LIKE LOWER(CONCAT('%', :search, '%')))
          AND (:cuisine IS NULL OR LOWER(r.cuisineType) LIKE LOWER(CONCAT('%', :cuisine, '%')))
          AND (:minRating IS NULL OR r.averageRating >= :minRating)
          AND (:openOnly IS NULL OR :openOnly = false OR r.isOpen = true)
          AND (:maxDeliveryFee IS NULL OR r.deliveryFee <= :maxDeliveryFee)
        """)
    Page<Restaurant> searchApprovedRestaurants(
            @Param("approvalStatus") ApprovalStatus approvalStatus,
            @Param("search") String search,
            @Param("cuisine") String cuisine,
            @Param("minRating") BigDecimal minRating,
            @Param("openOnly") Boolean openOnly,
            @Param("maxDeliveryFee") BigDecimal maxDeliveryFee,
            Pageable pageable
    );

    @EntityGraph(attributePaths = {"owner"})
    Page<Restaurant> findByActiveTrue(Pageable pageable);

    @EntityGraph(attributePaths = {"owner"})
    Page<Restaurant> findByApprovalStatusAndActiveTrue(ApprovalStatus approvalStatus, Pageable pageable);
}
