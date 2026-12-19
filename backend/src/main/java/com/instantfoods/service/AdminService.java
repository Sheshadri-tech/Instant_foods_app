package com.instantfoods.service;

import com.instantfoods.dto.*;
import com.instantfoods.enums.ApprovalStatus;
import com.instantfoods.enums.Role;

public interface AdminService {
    AdminDashboardResponse getDashboard();
    PagedResponse<UserResponse> getAllUsers(Role role, String search, int page, int size);
    UserResponse updateUserStatus(Long userId, boolean active);
    PagedResponse<RestaurantResponse> getAllRestaurants(ApprovalStatus status, int page, int size);
    RestaurantResponse approveOrRejectRestaurant(Long restaurantId, ApprovalStatus status);
    PagedResponse<DeliveryPartnerResponse> getAllDeliveryPartners(int page, int size);
    DeliveryPartnerResponse verifyDeliveryPartner(Long partnerId, boolean verified);
    PagedResponse<OrderResponse> getAllOrders(int page, int size);
    DeliveryResponse assignDeliveryPartner(Long orderId, Long deliveryPartnerId);
    PagedResponse<PaymentResponse> getAllPayments(int page, int size);
    AdminDashboardResponse getReports();
}
