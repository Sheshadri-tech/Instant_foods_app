package com.instantfoods.service.impl;

import com.instantfoods.dto.*;
import com.instantfoods.entity.FoodCategory;
import com.instantfoods.entity.FoodItem;
import com.instantfoods.entity.Restaurant;
import com.instantfoods.enums.ApprovalStatus;
import com.instantfoods.exception.ForbiddenException;
import com.instantfoods.exception.ResourceNotFoundException;
import com.instantfoods.repository.FoodCategoryRepository;
import com.instantfoods.repository.FoodItemRepository;
import com.instantfoods.repository.RestaurantRepository;
import com.instantfoods.service.FoodService;
import com.instantfoods.util.DtoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FoodServiceImpl implements FoodService {

    private final FoodCategoryRepository categoryRepository;
    private final FoodItemRepository foodItemRepository;
    private final RestaurantRepository restaurantRepository;

    @Override
    @Transactional(readOnly = true)
    public List<FoodCategoryResponse> getCategories(Long restaurantId) {
        List<FoodCategory> categories = restaurantId != null
                ? categoryRepository.findByRestaurantIdOrRestaurantIsNullAndActiveTrueOrderByDisplayOrderAscNameAsc(restaurantId)
                : categoryRepository.findByActiveTrueOrderByDisplayOrderAscNameAsc();
        return categories.stream().map(DtoMapper::toCategoryResponse).toList();
    }

    @Override
    @Transactional
    public FoodCategoryResponse createCategory(Long userId, boolean isAdmin, FoodCategoryRequest request) {
        Restaurant restaurant = null;
        if (request.getRestaurantId() != null) {
            restaurant = verifyRestaurantOwnership(userId, isAdmin, request.getRestaurantId());
        } else if (!isAdmin) {
            throw new ForbiddenException("Only administrators can create global food categories");
        }

        FoodCategory category = FoodCategory.builder()
                .name(request.getName().trim())
                .description(request.getDescription())
                .imageUrl(request.getImageUrl())
                .restaurant(restaurant)
                .displayOrder(request.getDisplayOrder() != null ? request.getDisplayOrder() : 0)
                .active(request.isActive())
                .build();

        return DtoMapper.toCategoryResponse(categoryRepository.save(category));
    }

    @Override
    @Transactional
    public FoodCategoryResponse updateCategory(Long userId, boolean isAdmin, Long categoryId, FoodCategoryRequest request) {
        FoodCategory category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        if (category.getRestaurant() != null) {
            verifyRestaurantOwnership(userId, isAdmin, category.getRestaurant().getId());
        } else if (!isAdmin) {
            throw new ForbiddenException("Only administrators can update global categories");
        }

        category.setName(request.getName().trim());
        category.setDescription(request.getDescription());
        category.setImageUrl(request.getImageUrl());
        if (request.getDisplayOrder() != null) {
            category.setDisplayOrder(request.getDisplayOrder());
        }
        category.setActive(request.isActive());
        return DtoMapper.toCategoryResponse(categoryRepository.save(category));
    }

    @Override
    @Transactional
    public void deleteCategory(Long userId, boolean isAdmin, Long categoryId) {
        FoodCategory category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        if (category.getRestaurant() != null) {
            verifyRestaurantOwnership(userId, isAdmin, category.getRestaurant().getId());
        } else if (!isAdmin) {
            throw new ForbiddenException("Only administrators can delete global categories");
        }
        category.setActive(false);
        categoryRepository.save(category);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<FoodItemResponse> searchFoodItems(Long restaurantId, Long categoryId, Boolean vegetarian,
                                                           Boolean availableOnly, Boolean recommendedOnly,
                                                           String search, boolean includeUnapproved,
                                                           int page, int size, String sortBy, String sortDir) {
        String resolvedSort = StringUtils.hasText(sortBy) ? sortBy : "recommended";
        Sort.Direction direction = "asc".equalsIgnoreCase(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC;
        PageRequest pageable = PageRequest.of(page, size, Sort.by(direction, resolvedSort));

        String cleanSearch = StringUtils.hasText(search) ? search.trim() : null;
        Page<FoodItemResponse> results = foodItemRepository.searchFoods(
                !includeUnapproved,
                ApprovalStatus.APPROVED,
                restaurantId,
                categoryId,
                vegetarian,
                availableOnly,
                recommendedOnly,
                cleanSearch,
                pageable
        ).map(DtoMapper::toFoodItemResponse);

        return PagedResponse.from(results);
    }

    @Override
    @Transactional(readOnly = true)
    public FoodItemResponse getFoodItemById(Long id) {
        FoodItem item = foodItemRepository.findWithDetailsById(id)
                .filter(FoodItem::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Food item not found"));
        return DtoMapper.toFoodItemResponse(item);
    }

    @Override
    @Transactional
    public FoodItemResponse createFoodItem(Long ownerId, boolean isAdmin, FoodItemRequest request) {
        Restaurant restaurant = verifyRestaurantOwnership(ownerId, isAdmin, request.getRestaurantId());
        FoodCategory category = categoryRepository.findById(request.getCategoryId())
                .filter(FoodCategory::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Food category not found"));

        FoodItem item = FoodItem.builder()
                .restaurant(restaurant)
                .category(category)
                .name(request.getName().trim())
                .description(request.getDescription())
                .price(request.getPrice())
                .imageUrl(request.getImageUrl())
                .vegetarian(request.isVegetarian())
                .available(request.isAvailable() && (request.getStockQuantity() == null || request.getStockQuantity() > 0))
                .stockQuantity(request.getStockQuantity() != null ? request.getStockQuantity() : 50)
                .preparationTimeMinutes(request.getPreparationTimeMinutes() != null ? request.getPreparationTimeMinutes() : 15)
                .recommended(request.isRecommended())
                .active(true)
                .build();

        return DtoMapper.toFoodItemResponse(foodItemRepository.save(item));
    }

    @Override
    @Transactional
    public FoodItemResponse updateFoodItem(Long ownerId, boolean isAdmin, Long foodId, FoodItemRequest request) {
        FoodItem item = foodItemRepository.findWithDetailsById(foodId)
                .filter(FoodItem::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Food item not found"));

        verifyRestaurantOwnership(ownerId, isAdmin, item.getRestaurant().getId());

        FoodCategory category = categoryRepository.findById(request.getCategoryId())
                .filter(FoodCategory::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Food category not found"));

        item.setCategory(category);
        item.setName(request.getName().trim());
        item.setDescription(request.getDescription());
        item.setPrice(request.getPrice());
        item.setImageUrl(request.getImageUrl());
        item.setVegetarian(request.isVegetarian());
        item.setStockQuantity(request.getStockQuantity() != null ? request.getStockQuantity() : item.getStockQuantity());
        item.setAvailable(request.isAvailable() && item.getStockQuantity() > 0);
        if (request.getPreparationTimeMinutes() != null) {
            item.setPreparationTimeMinutes(request.getPreparationTimeMinutes());
        }
        item.setRecommended(request.isRecommended());

        return DtoMapper.toFoodItemResponse(foodItemRepository.save(item));
    }

    @Override
    @Transactional
    public FoodItemResponse toggleAvailability(Long ownerId, Long foodId, boolean available) {
        FoodItem item = foodItemRepository.findWithDetailsById(foodId)
                .filter(FoodItem::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Food item not found"));
        verifyRestaurantOwnership(ownerId, false, item.getRestaurant().getId());
        item.setAvailable(available);
        return DtoMapper.toFoodItemResponse(foodItemRepository.save(item));
    }

    @Override
    @Transactional
    public void deleteFoodItem(Long ownerId, boolean isAdmin, Long foodId) {
        FoodItem item = foodItemRepository.findWithDetailsById(foodId)
                .filter(FoodItem::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Food item not found"));
        verifyRestaurantOwnership(ownerId, isAdmin, item.getRestaurant().getId());
        item.setActive(false);
        item.setAvailable(false);
        foodItemRepository.save(item);
    }

    private Restaurant verifyRestaurantOwnership(Long userId, boolean isAdmin, Long restaurantId) {
        Restaurant restaurant = restaurantRepository.findWithOwnerById(restaurantId)
                .filter(Restaurant::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));
        if (!isAdmin && !restaurant.getOwner().getId().equals(userId)) {
            throw new ForbiddenException("You do not have permission to manage food items for this restaurant");
        }
        return restaurant;
    }
}
