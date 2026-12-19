package com.instantfoods.repository;

import com.instantfoods.entity.FoodCategory;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FoodCategoryRepository extends JpaRepository<FoodCategory, Long> {
    @EntityGraph(attributePaths = {"restaurant"})
    List<FoodCategory> findByActiveTrueOrderByDisplayOrderAscNameAsc();

    @EntityGraph(attributePaths = {"restaurant"})
    List<FoodCategory> findByRestaurantIdOrRestaurantIsNullAndActiveTrueOrderByDisplayOrderAscNameAsc(Long restaurantId);
}
