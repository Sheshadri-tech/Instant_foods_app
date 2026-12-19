package com.instantfoods.controller;

import com.instantfoods.dto.AddCartItemRequest;
import com.instantfoods.dto.ApiResponse;
import com.instantfoods.dto.CartResponse;
import com.instantfoods.dto.UpdateCartItemRequest;
import com.instantfoods.security.SecurityUtils;
import com.instantfoods.service.CartService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
@PreAuthorize("hasRole('CUSTOMER')")
@Tag(name = "Shopping Cart", description = "Customer shopping cart operations")
public class CartController {

    private final CartService cartService;

    @GetMapping
    public ResponseEntity<ApiResponse<CartResponse>> getCart() {
        return ResponseEntity.ok(ApiResponse.ok(cartService.getCart(SecurityUtils.getCurrentUserId())));
    }

    @PostMapping("/items")
    public ResponseEntity<ApiResponse<CartResponse>> addItem(@Valid @RequestBody AddCartItemRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Item added to cart",
                cartService.addItem(SecurityUtils.getCurrentUserId(), request)));
    }

    @PutMapping("/items/{id}")
    public ResponseEntity<ApiResponse<CartResponse>> updateItem(
            @PathVariable Long id, @Valid @RequestBody UpdateCartItemRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Cart item updated",
                cartService.updateItemQuantity(SecurityUtils.getCurrentUserId(), id, request)));
    }

    @DeleteMapping("/items/{id}")
    public ResponseEntity<ApiResponse<CartResponse>> removeItem(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Item removed from cart",
                cartService.removeItem(SecurityUtils.getCurrentUserId(), id)));
    }

    @PostMapping("/coupon")
    public ResponseEntity<ApiResponse<CartResponse>> applyCoupon(@RequestBody Map<String, String> body) {
        return ResponseEntity.ok(ApiResponse.ok("Coupon applied",
                cartService.applyCoupon(SecurityUtils.getCurrentUserId(), body.getOrDefault("code", ""))));
    }

    @DeleteMapping("/coupon")
    public ResponseEntity<ApiResponse<CartResponse>> removeCoupon() {
        return ResponseEntity.ok(ApiResponse.ok("Coupon removed",
                cartService.removeCoupon(SecurityUtils.getCurrentUserId())));
    }

    @DeleteMapping
    public ResponseEntity<ApiResponse<Void>> clearCart() {
        cartService.clearCart(SecurityUtils.getCurrentUserId());
        return ResponseEntity.ok(ApiResponse.ok("Cart cleared", null));
    }
}
