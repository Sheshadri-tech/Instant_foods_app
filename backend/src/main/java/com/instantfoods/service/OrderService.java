package com.instantfoods.service;

import com.instantfoods.dto.*;
import com.instantfoods.enums.OrderStatus;
import com.instantfoods.enums.Role;

public interface OrderService {
    OrderResponse placeOrder(Long customerId, PlaceOrderRequest request);
    PagedResponse<OrderResponse> getMyOrders(Long customerId, int page, int size);
    OrderResponse getOrderById(Long userId, Role role, Long orderId);
    PagedResponse<OrderResponse> getRestaurantOrders(Long ownerId, Long restaurantId, OrderStatus status, int page, int size);
    OrderResponse updateOrderStatus(Long userId, Role role, Long orderId, UpdateOrderStatusRequest request);
    OrderResponse cancelOrder(Long userId, Role role, Long orderId, CancelOrderRequest request);
}
