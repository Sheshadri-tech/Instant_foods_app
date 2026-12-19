package com.instantfoods.repository;

import com.instantfoods.entity.FoodItem;
import com.instantfoods.enums.ApprovalStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface FoodItemRepository extends JpaRepository<FoodItem, Long> {

    @EntityGraph(attributePaths = {"restaurant", "category"})
    Optional<FoodItem> findWithDetailsById(Long id);

    @EntityGraph(attributePaths = {"restaurant", "category"})
    @Query("""
        SELECT f FROM FoodItem f
        JOIN f.restaurant r
        JOIN f.category c
        WHERE f.active = true
          AND r.active = true
          AND (:approvedOnly = false OR r.approvalStatus = :approvedStatus)
          AND (:restaurantId IS NULL OR r.id = :restaurantId)
          AND (:categoryId IS NULL OR c.id = :categoryId)
          AND (:vegetarian IS NULL OR f.vegetarian = :vegetarian)
          AND (:availableOnly IS NULL OR :availableOnly = false OR f.available = true)
          AND (:recommendedOnly IS NULL OR :recommendedOnly = false OR f.recommended = true)
          AND (:search IS NULL OR LOWER(f.name) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(f.description) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(r.name) LIKE LOWER(CONCAT('%', :search, '%')))
        """)
    Page<FoodItem> searchFoods(
            @Param("approvedOnly") boolean approvedOnly,
            @Param("approvedStatus") ApprovalStatus approvedStatus,
            @Param("restaurantId") Long restaurantId,
            @Param("categoryId") Long categoryId,
            @Param("vegetarian") Boolean vegetarian,
            @Param("availableOnly") Boolean availableOnly,
            @Param("recommendedOnly") Boolean recommendedOnly,
            @Param("search") String search,
            Pageable pageable
    );
}
