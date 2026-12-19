package com.instantfoods.service;

import com.instantfoods.dto.AddCartItemRequest;
import com.instantfoods.dto.CartResponse;
import com.instantfoods.dto.UpdateCartItemRequest;

public interface CartService {
    CartResponse getCart(Long userId);
    CartResponse addItem(Long userId, AddCartItemRequest request);
    CartResponse updateItemQuantity(Long userId, Long cartItemId, UpdateCartItemRequest request);
    CartResponse removeItem(Long userId, Long cartItemId);
    CartResponse applyCoupon(Long userId, String couponCode);
    CartResponse removeCoupon(Long userId);
    void clearCart(Long userId);
}
