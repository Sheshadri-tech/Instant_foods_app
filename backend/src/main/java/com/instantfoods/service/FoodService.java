package com.instantfoods.service;

import com.instantfoods.dto.*;

import java.util.List;

public interface FoodService {
    List<FoodCategoryResponse> getCategories(Long restaurantId);
    FoodCategoryResponse createCategory(Long userId, boolean isAdmin, FoodCategoryRequest request);
    FoodCategoryResponse updateCategory(Long userId, boolean isAdmin, Long categoryId, FoodCategoryRequest request);
    void deleteCategory(Long userId, boolean isAdmin, Long categoryId);

    PagedResponse<FoodItemResponse> searchFoodItems(Long restaurantId, Long categoryId, Boolean vegetarian,
                                                    Boolean availableOnly, Boolean recommendedOnly,
                                                    String search, boolean includeUnapproved,
                                                    int page, int size, String sortBy, String sortDir);
    FoodItemResponse getFoodItemById(Long id);
    FoodItemResponse createFoodItem(Long ownerId, boolean isAdmin, FoodItemRequest request);
    FoodItemResponse updateFoodItem(Long ownerId, boolean isAdmin, Long foodId, FoodItemRequest request);
    FoodItemResponse toggleAvailability(Long ownerId, Long foodId, boolean available);
    void deleteFoodItem(Long ownerId, boolean isAdmin, Long foodId);
}
