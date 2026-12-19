package com.instantfoods.controller;

import com.instantfoods.dto.ApiResponse;
import com.instantfoods.dto.FoodCategoryRequest;
import com.instantfoods.dto.FoodCategoryResponse;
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

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
@Tag(name = "Food Categories", description = "Global and restaurant-specific food categories")
public class FoodCategoryController {

    private final FoodService foodService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<FoodCategoryResponse>>> getCategories(
            @RequestParam(required = false) Long restaurantId) {
        return ResponseEntity.ok(ApiResponse.ok(foodService.getCategories(restaurantId)));
    }

    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<ApiResponse<List<FoodCategoryResponse>>> getCategoriesForRestaurant(
            @PathVariable Long restaurantId) {
        return ResponseEntity.ok(ApiResponse.ok(foodService.getCategories(restaurantId)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<FoodCategoryResponse>> createCategory(
            @Valid @RequestBody FoodCategoryRequest request) {
        CustomUserDetails user = SecurityUtils.getCurrentUser();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Category created",
                        foodService.createCategory(user.getId(), user.getRole() == Role.ADMIN, request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<FoodCategoryResponse>> updateCategory(
            @PathVariable Long id, @Valid @RequestBody FoodCategoryRequest request) {
        CustomUserDetails user = SecurityUtils.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok("Category updated",
                foodService.updateCategory(user.getId(), user.getRole() == Role.ADMIN, id, request)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteCategory(@PathVariable Long id) {
        CustomUserDetails user = SecurityUtils.getCurrentUser();
        foodService.deleteCategory(user.getId(), user.getRole() == Role.ADMIN, id);
        return ResponseEntity.ok(ApiResponse.ok("Category deleted", null));
    }
}
