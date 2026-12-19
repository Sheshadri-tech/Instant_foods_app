package com.instantfoods.controller;

import com.instantfoods.dto.ApiResponse;
import com.instantfoods.dto.FoodItemRequest;
import com.instantfoods.dto.FoodItemResponse;
import com.instantfoods.dto.PagedResponse;
import com.instantfoods.enums.Role;
import com.instantfoods.security.CustomUserDetails;
import com.instantfoods.security.SecurityUtils;
import com.instantfoods.service.FoodService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/foods")
@RequiredArgsConstructor
@Tag(name = "Food Items", description = "Browse and manage restaurant menu items")
public class FoodController {

    private final FoodService foodService;

    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<FoodItemResponse>>> searchFoods(
            @RequestParam(required = false) Long restaurantId,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Boolean vegetarian,
            @RequestParam(required = false) Boolean availableOnly,
            @RequestParam(required = false) Boolean recommendedOnly,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "false") boolean includeUnapproved,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "recommended") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        return ResponseEntity.ok(ApiResponse.ok(foodService.searchFoodItems(
                restaurantId, categoryId, vegetarian, availableOnly, recommendedOnly,
                search, includeUnapproved, page, size, sortBy, sortDir)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<FoodItemResponse>> getFoodById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(foodService.getFoodItemById(id)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<FoodItemResponse>> createFood(@Valid @RequestBody FoodItemRequest request) {
        CustomUserDetails user = SecurityUtils.getCurrentUser();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Food item added",
                        foodService.createFoodItem(user.getId(), user.getRole() == Role.ADMIN, request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<FoodItemResponse>> updateFood(
            @PathVariable Long id, @Valid @RequestBody FoodItemRequest request) {
        CustomUserDetails user = SecurityUtils.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok("Food item updated",
                foodService.updateFoodItem(user.getId(), user.getRole() == Role.ADMIN, id, request)));
    }

    @PatchMapping("/{id}/availability")
    @PreAuthorize("hasRole('RESTAURANT_OWNER')")
    public ResponseEntity<ApiResponse<FoodItemResponse>> toggleAvailability(
            @PathVariable Long id, @RequestBody Map<String, Boolean> body) {
        boolean available = Boolean.TRUE.equals(body.get("available"));
        return ResponseEntity.ok(ApiResponse.ok("Food availability updated",
                foodService.toggleAvailability(SecurityUtils.getCurrentUserId(), id, available)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteFood(@PathVariable Long id) {
        CustomUserDetails user = SecurityUtils.getCurrentUser();
        foodService.deleteFoodItem(user.getId(), user.getRole() == Role.ADMIN, id);
        return ResponseEntity.ok(ApiResponse.ok("Food item deleted", null));
    }
}
