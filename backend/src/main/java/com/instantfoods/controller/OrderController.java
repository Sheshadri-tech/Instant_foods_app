package com.instantfoods.controller;

import com.instantfoods.dto.*;
import com.instantfoods.security.CustomUserDetails;
import com.instantfoods.security.SecurityUtils;
import com.instantfoods.service.OrderService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Tag(name = "Orders", description = "Order placement, tracking, status transitions, and cancellation")
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<OrderResponse>> placeOrder(@Valid @RequestBody PlaceOrderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Order placed successfully",
                        orderService.placeOrder(SecurityUtils.getCurrentUserId(), request)));
    }

    @GetMapping("/my-orders")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<PagedResponse<OrderResponse>>> getMyOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.ok(orderService.getMyOrders(SecurityUtils.getCurrentUserId(), page, size)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderById(@PathVariable Long id) {
        CustomUserDetails user = SecurityUtils.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok(orderService.getOrderById(user.getId(), user.getRole(), id)));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER', 'DELIVERY_PARTNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<OrderResponse>> updateOrderStatus(
            @PathVariable Long id, @Valid @RequestBody UpdateOrderStatusRequest request) {
        CustomUserDetails user = SecurityUtils.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok("Order status updated",
                orderService.updateOrderStatus(user.getId(), user.getRole(), id, request)));
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<ApiResponse<OrderResponse>> cancelOrder(
            @PathVariable Long id, @RequestBody(required = false) CancelOrderRequest request) {
        CustomUserDetails user = SecurityUtils.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok("Order cancelled",
                orderService.cancelOrder(user.getId(), user.getRole(), id, request)));
    }
}
