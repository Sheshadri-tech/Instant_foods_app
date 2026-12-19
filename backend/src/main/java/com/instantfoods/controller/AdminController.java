package com.instantfoods.controller;

import com.instantfoods.dto.*;
import com.instantfoods.enums.ApprovalStatus;
import com.instantfoods.enums.Role;
import com.instantfoods.service.AdminService;
import com.instantfoods.service.FoodService;
import com.instantfoods.service.ReviewService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin", description = "Platform administration, approvals, analytics, and moderation")
public class AdminController {

    private final AdminService adminService;
    private final FoodService foodService;
    private final ReviewService reviewService;

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<AdminDashboardResponse>> getDashboard() {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getDashboard()));
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<PagedResponse<UserResponse>>> getAllUsers(
            @RequestParam(required = false) Role role,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getAllUsers(role, search, page, size)));
    }

    @PatchMapping("/users/{id}/status")
    public ResponseEntity<ApiResponse<UserResponse>> updateUserStatus(
            @PathVariable Long id, @RequestBody UserStatusRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("User status updated",
                adminService.updateUserStatus(id, request.isActive())));
    }

    @GetMapping("/restaurants")
    public ResponseEntity<ApiResponse<PagedResponse<RestaurantResponse>>> getAllRestaurants(
            @RequestParam(required = false) ApprovalStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getAllRestaurants(status, page, size)));
    }

    @PatchMapping("/restaurants/{id}/approval")
    public ResponseEntity<ApiResponse<RestaurantResponse>> approveOrRejectRestaurant(
            @PathVariable Long id, @Valid @RequestBody RestaurantApprovalRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Restaurant approval updated",
                adminService.approveOrRejectRestaurant(id, request.getApprovalStatus())));
    }

    @GetMapping("/delivery-partners")
    public ResponseEntity<ApiResponse<PagedResponse<DeliveryPartnerResponse>>> getAllDeliveryPartners(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getAllDeliveryPartners(page, size)));
    }

    @PatchMapping("/delivery-partners/{id}/verify")
    public ResponseEntity<ApiResponse<DeliveryPartnerResponse>> verifyDeliveryPartner(
            @PathVariable Long id, @RequestBody Map<String, Boolean> body) {
        boolean verified = Boolean.TRUE.equals(body.get("verified"));
        return ResponseEntity.ok(ApiResponse.ok("Delivery partner verification updated",
                adminService.verifyDeliveryPartner(id, verified)));
    }

    @GetMapping("/foods")
    public ResponseEntity<ApiResponse<PagedResponse<FoodItemResponse>>> getAllFoods(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(
                foodService.searchFoodItems(null, null, null, null, null, search, true, page, size, "createdAt", "desc")));
    }

    @GetMapping("/orders")
    public ResponseEntity<ApiResponse<PagedResponse<OrderResponse>>> getAllOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getAllOrders(page, size)));
    }

    @PostMapping("/orders/{orderId}/assign-delivery")
    public ResponseEntity<ApiResponse<DeliveryResponse>> assignDelivery(
            @PathVariable Long orderId, @Valid @RequestBody AssignDeliveryRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Delivery partner assigned",
                adminService.assignDeliveryPartner(orderId, request.getDeliveryPartnerId())));
    }

    @GetMapping("/payments")
    public ResponseEntity<ApiResponse<PagedResponse<PaymentResponse>>> getAllPayments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getAllPayments(page, size)));
    }

    @GetMapping("/reviews")
    public ResponseEntity<ApiResponse<PagedResponse<ReviewResponse>>> getAllReviews(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(reviewService.getAllReviewsForAdmin(page, size)));
    }

    @PatchMapping("/reviews/{id}/moderate")
    public ResponseEntity<ApiResponse<ReviewResponse>> moderateReview(
            @PathVariable Long id, @RequestBody ModerateReviewRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Review moderated", reviewService.moderateReview(id, request)));
    }

    @GetMapping("/reports")
    public ResponseEntity<ApiResponse<AdminDashboardResponse>> getReports() {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getReports()));
    }
}
