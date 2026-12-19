package com.instantfoods.controller;

import com.instantfoods.dto.*;
import com.instantfoods.enums.OrderStatus;
import com.instantfoods.enums.Role;
import com.instantfoods.security.CustomUserDetails;
import com.instantfoods.security.SecurityUtils;
import com.instantfoods.service.OrderService;
import com.instantfoods.service.RestaurantService;
import com.instantfoods.service.ReviewService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/restaurants")
@RequiredArgsConstructor
@Tag(name = "Restaurants", description = "Restaurant discovery and owner management")
public class RestaurantController {

    private final RestaurantService restaurantService;
    private final OrderService orderService;
    private final ReviewService reviewService;

    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<RestaurantResponse>>> searchRestaurants(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String cuisine,
            @RequestParam(required = false) BigDecimal minRating,
            @RequestParam(required = false) Boolean openOnly,
            @RequestParam(required = false) BigDecimal maxDeliveryFee,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(defaultValue = "averageRating") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        return ResponseEntity.ok(ApiResponse.ok(restaurantService.searchRestaurants(
                search, cuisine, minRating, openOnly, maxDeliveryFee, page, size, sortBy, sortDir)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<RestaurantResponse>> getRestaurantById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(restaurantService.getRestaurantById(id)));
    }

    @GetMapping("/{id}/reviews")
    public ResponseEntity<ApiResponse<PagedResponse<ReviewResponse>>> getRestaurantReviews(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.ok(reviewService.getRestaurantReviews(id, page, size)));
    }

    @GetMapping("/my-restaurants")
    @PreAuthorize("hasRole('RESTAURANT_OWNER')")
    public ResponseEntity<ApiResponse<List<RestaurantResponse>>> getMyRestaurants() {
        return ResponseEntity.ok(ApiResponse.ok(restaurantService.getMyRestaurants(SecurityUtils.getCurrentUserId())));
    }

    @PostMapping
    @PreAuthorize("hasRole('RESTAURANT_OWNER')")
    public ResponseEntity<ApiResponse<RestaurantResponse>> createRestaurant(@Valid @RequestBody RestaurantRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Restaurant created and submitted for admin approval",
                        restaurantService.createRestaurant(SecurityUtils.getCurrentUserId(), request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<RestaurantResponse>> updateRestaurant(
            @PathVariable Long id, @Valid @RequestBody RestaurantRequest request) {
        CustomUserDetails user = SecurityUtils.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok("Restaurant updated",
                restaurantService.updateRestaurant(user.getId(), user.getRole() == Role.ADMIN, id, request)));
    }

    @PatchMapping("/{id}/availability")
    @PreAuthorize("hasRole('RESTAURANT_OWNER')")
    public ResponseEntity<ApiResponse<RestaurantResponse>> toggleAvailability(
            @PathVariable Long id, @RequestBody Map<String, Boolean> body) {
        boolean isOpen = Boolean.TRUE.equals(body.get("isOpen"));
        return ResponseEntity.ok(ApiResponse.ok("Availability updated",
                restaurantService.toggleAvailability(SecurityUtils.getCurrentUserId(), id, isOpen)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteRestaurant(@PathVariable Long id) {
        CustomUserDetails user = SecurityUtils.getCurrentUser();
        restaurantService.deleteRestaurant(user.getId(), user.getRole() == Role.ADMIN, id);
        return ResponseEntity.ok(ApiResponse.ok("Restaurant deleted", null));
    }

    @GetMapping("/{id}/dashboard")
    @PreAuthorize("hasRole('RESTAURANT_OWNER')")
    public ResponseEntity<ApiResponse<RestaurantDashboardResponse>> getDashboard(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(
                restaurantService.getDashboard(SecurityUtils.getCurrentUserId(), id)));
    }

    @GetMapping("/{id}/orders")
    @PreAuthorize("hasRole('RESTAURANT_OWNER')")
    public ResponseEntity<ApiResponse<PagedResponse<OrderResponse>>> getRestaurantOrders(
            @PathVariable Long id,
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(
                orderService.getRestaurantOrders(SecurityUtils.getCurrentUserId(), id, status, page, size)));
    }
}
