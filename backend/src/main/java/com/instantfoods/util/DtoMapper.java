package com.instantfoods.util;

import com.instantfoods.dto.*;
import com.instantfoods.entity.*;

import java.util.Collections;
import java.util.List;

public final class DtoMapper {

    private DtoMapper() {}

    public static UserResponse toUserResponse(User u) {
        return UserResponse.builder()
                .id(u.getId())
                .fullName(u.getFullName())
                .email(u.getEmail())
                .phone(u.getPhone())
                .role(u.getRole())
                .active(u.isActive())
                .profileImageUrl(u.getProfileImageUrl())
                .createdAt(u.getCreatedAt())
                .build();
    }

    public static AddressResponse toAddressResponse(Address a) {
        return AddressResponse.builder()
                .id(a.getId())
                .label(a.getLabel())
                .streetAddress(a.getStreetAddress())
                .apartment(a.getApartment())
                .city(a.getCity())
                .state(a.getState())
                .postalCode(a.getPostalCode())
                .landmark(a.getLandmark())
                .latitude(a.getLatitude())
                .longitude(a.getLongitude())
                .isDefault(a.isDefault())
                .createdAt(a.getCreatedAt())
                .build();
    }

    public static RestaurantResponse toRestaurantResponse(Restaurant r) {
        return RestaurantResponse.builder()
                .id(r.getId())
                .ownerId(r.getOwner().getId())
                .ownerName(r.getOwner().getFullName())
                .name(r.getName())
                .description(r.getDescription())
                .cuisineType(r.getCuisineType())
                .phone(r.getPhone())
                .email(r.getEmail())
                .address(r.getAddress())
                .city(r.getCity())
                .state(r.getState())
                .postalCode(r.getPostalCode())
                .imageUrl(r.getImageUrl())
                .openingTime(r.getOpeningTime())
                .closingTime(r.getClosingTime())
                .deliveryFee(r.getDeliveryFee())
                .minOrderAmount(r.getMinOrderAmount())
                .avgPrepTimeMinutes(r.getAvgPrepTimeMinutes())
                .averageRating(r.getAverageRating())
                .totalReviews(r.getTotalReviews())
                .isOpen(r.isOpen())
                .approvalStatus(r.getApprovalStatus())
                .active(r.isActive())
                .createdAt(r.getCreatedAt())
                .build();
    }

    public static FoodCategoryResponse toCategoryResponse(FoodCategory c) {
        return FoodCategoryResponse.builder()
                .id(c.getId())
                .name(c.getName())
                .description(c.getDescription())
                .imageUrl(c.getImageUrl())
                .restaurantId(c.getRestaurant() != null ? c.getRestaurant().getId() : null)
                .restaurantName(c.getRestaurant() != null ? c.getRestaurant().getName() : "Global")
                .active(c.isActive())
                .displayOrder(c.getDisplayOrder())
                .build();
    }

    public static FoodItemResponse toFoodItemResponse(FoodItem f) {
        return FoodItemResponse.builder()
                .id(f.getId())
                .restaurantId(f.getRestaurant().getId())
                .restaurantName(f.getRestaurant().getName())
                .restaurantOpen(f.getRestaurant().isOpen())
                .categoryId(f.getCategory().getId())
                .categoryName(f.getCategory().getName())
                .name(f.getName())
                .description(f.getDescription())
                .price(f.getPrice())
                .imageUrl(f.getImageUrl())
                .vegetarian(f.isVegetarian())
                .available(f.isAvailable())
                .stockQuantity(f.getStockQuantity())
                .preparationTimeMinutes(f.getPreparationTimeMinutes())
                .recommended(f.isRecommended())
                .active(f.isActive())
                .createdAt(f.getCreatedAt())
                .build();
    }

    public static OrderResponse toOrderResponse(Orders o, boolean reviewed) {
        List<OrderItemResponse> itemResponses = o.getItems() == null ? Collections.emptyList()
                : o.getItems().stream().map(oi -> OrderItemResponse.builder()
                .id(oi.getId())
                .foodItemId(oi.getFoodItem().getId())
                .foodNameSnapshot(oi.getFoodNameSnapshot())
                .unitPriceSnapshot(oi.getUnitPriceSnapshot())
                .quantity(oi.getQuantity())
                .totalPrice(oi.getTotalPrice())
                .vegetarianSnapshot(oi.isVegetarianSnapshot())
                .build()).toList();

        Delivery delivery = o.getDelivery();
        DeliveryPartner partner = delivery != null ? delivery.getDeliveryPartner() : null;

        return OrderResponse.builder()
                .id(o.getId())
                .orderNumber(o.getOrderNumber())
                .customerId(o.getCustomer().getId())
                .customerName(o.getCustomer().getFullName())
                .customerPhone(o.getCustomer().getPhone())
                .restaurantId(o.getRestaurant().getId())
                .restaurantName(o.getRestaurant().getName())
                .restaurantAddress(o.getRestaurant().getAddress() + ", " + o.getRestaurant().getCity())
                .restaurantPhone(o.getRestaurant().getPhone())
                .deliveryAddressSnapshot(o.getDeliveryAddressSnapshot())
                .deliveryStreet(o.getDeliveryStreet())
                .deliveryCity(o.getDeliveryCity())
                .deliveryState(o.getDeliveryState())
                .deliveryPostalCode(o.getDeliveryPostalCode())
                .deliveryPhone(o.getDeliveryPhone())
                .status(o.getStatus())
                .paymentMethod(o.getPaymentMethod())
                .paymentStatus(o.getPaymentStatus())
                .subtotal(o.getSubtotal())
                .deliveryFee(o.getDeliveryFee())
                .taxAmount(o.getTaxAmount())
                .discountAmount(o.getDiscountAmount())
                .totalAmount(o.getTotalAmount())
                .couponCode(o.getCouponCode())
                .specialInstructions(o.getSpecialInstructions())
                .rejectionReason(o.getRejectionReason())
                .cancellationReason(o.getCancellationReason())
                .estimatedDeliveryTime(o.getEstimatedDeliveryTime())
                .deliveredAt(o.getDeliveredAt())
                .createdAt(o.getCreatedAt())
                .updatedAt(o.getUpdatedAt())
                .items(itemResponses)
                .deliveryId(delivery != null ? delivery.getId() : null)
                .deliveryStatus(delivery != null ? delivery.getStatus() : null)
                .deliveryPartnerName(partner != null ? partner.getUser().getFullName() : null)
                .deliveryPartnerPhone(partner != null ? partner.getUser().getPhone() : null)
                .reviewed(reviewed)
                .build();
    }

    public static PaymentResponse toPaymentResponse(Payment p) {
        return PaymentResponse.builder()
                .id(p.getId())
                .orderId(p.getOrder().getId())
                .orderNumber(p.getOrder().getOrderNumber())
                .customerName(p.getOrder().getCustomer().getFullName())
                .paymentMethod(p.getPaymentMethod())
                .paymentStatus(p.getPaymentStatus())
                .amount(p.getAmount())
                .currency(p.getCurrency())
                .razorpayOrderId(p.getRazorpayOrderId())
                .razorpayPaymentId(p.getRazorpayPaymentId())
                .refundId(p.getRefundId())
                .refundAmount(p.getRefundAmount())
                .refundReason(p.getRefundReason())
                .failureReason(p.getFailureReason())
                .paidAt(p.getPaidAt())
                .refundedAt(p.getRefundedAt())
                .createdAt(p.getCreatedAt())
                .build();
    }

    public static DeliveryPartnerResponse toDeliveryPartnerResponse(DeliveryPartner dp) {
        return DeliveryPartnerResponse.builder()
                .id(dp.getId())
                .userId(dp.getUser().getId())
                .fullName(dp.getUser().getFullName())
                .email(dp.getUser().getEmail())
                .phone(dp.getUser().getPhone())
                .vehicleType(dp.getVehicleType())
                .vehicleNumber(dp.getVehicleNumber())
                .licenseNumber(dp.getLicenseNumber())
                .available(dp.isAvailable())
                .currentLocation(dp.getCurrentLocation())
                .totalEarnings(dp.getTotalEarnings())
                .completedDeliveries(dp.getCompletedDeliveries())
                .rating(dp.getRating())
                .verified(dp.isVerified())
                .createdAt(dp.getCreatedAt())
                .build();
    }

    public static DeliveryResponse toDeliveryResponse(Delivery d) {
        Orders o = d.getOrder();
        DeliveryPartner dp = d.getDeliveryPartner();
        return DeliveryResponse.builder()
                .id(d.getId())
                .orderId(o.getId())
                .orderNumber(o.getOrderNumber())
                .orderStatus(o.getStatus())
                .status(d.getStatus())
                .deliveryPartnerId(dp != null ? dp.getId() : null)
                .deliveryPartnerName(dp != null ? dp.getUser().getFullName() : null)
                .deliveryPartnerPhone(dp != null ? dp.getUser().getPhone() : null)
                .restaurantId(o.getRestaurant().getId())
                .restaurantName(o.getRestaurant().getName())
                .restaurantAddress(o.getRestaurant().getAddress() + ", " + o.getRestaurant().getCity())
                .restaurantPhone(o.getRestaurant().getPhone())
                .customerName(o.getCustomer().getFullName())
                .customerPhone(o.getDeliveryPhone())
                .deliveryAddressSnapshot(o.getDeliveryAddressSnapshot())
                .paymentMethod(o.getPaymentMethod())
                .paymentStatus(o.getPaymentStatus())
                .orderTotalAmount(o.getTotalAmount())
                .deliveryFeeEarning(d.getDeliveryFeeEarning())
                .assignedAt(d.getAssignedAt())
                .acceptedAt(d.getAcceptedAt())
                .pickedUpAt(d.getPickedUpAt())
                .deliveredAt(d.getDeliveredAt())
                .notes(d.getNotes())
                .build();
    }

    public static ReviewResponse toReviewResponse(Review r) {
        return ReviewResponse.builder()
                .id(r.getId())
                .customerId(r.getCustomer().getId())
                .customerName(r.getCustomer().getFullName())
                .restaurantId(r.getRestaurant().getId())
                .restaurantName(r.getRestaurant().getName())
                .orderId(r.getOrder().getId())
                .foodItemId(r.getFoodItem() != null ? r.getFoodItem().getId() : null)
                .foodItemName(r.getFoodItem() != null ? r.getFoodItem().getName() : null)
                .rating(r.getRating())
                .comment(r.getComment())
                .approved(r.isApproved())
                .adminReply(r.getAdminReply())
                .createdAt(r.getCreatedAt())
                .build();
    }

    public static CouponResponse toCouponResponse(Coupon c) {
        return CouponResponse.builder()
                .id(c.getId())
                .code(c.getCode())
                .description(c.getDescription())
                .discountType(c.getDiscountType())
                .discountValue(c.getDiscountValue())
                .minOrderAmount(c.getMinOrderAmount())
                .maxDiscountAmount(c.getMaxDiscountAmount())
                .startDate(c.getStartDate())
                .expirationDate(c.getExpirationDate())
                .usageLimit(c.getUsageLimit())
                .usedCount(c.getUsedCount())
                .perCustomerLimit(c.getPerCustomerLimit())
                .active(c.isActive())
                .build();
    }

    public static NotificationResponse toNotificationResponse(Notification n) {
        return NotificationResponse.builder()
                .id(n.getId())
                .userId(n.getUser().getId())
                .title(n.getTitle())
                .message(n.getMessage())
                .type(n.getType())
                .referenceId(n.getReferenceId())
                .isRead(n.isRead())
                .createdAt(n.getCreatedAt())
                .build();
    }

    public static ComplaintResponse toComplaintResponse(Complaint c) {
        return ComplaintResponse.builder()
                .id(c.getId())
                .userId(c.getUser().getId())
                .userName(c.getUser().getFullName())
                .userEmail(c.getUser().getEmail())
                .orderId(c.getOrder() != null ? c.getOrder().getId() : null)
                .orderNumber(c.getOrder() != null ? c.getOrder().getOrderNumber() : null)
                .subject(c.getSubject())
                .description(c.getDescription())
                .status(c.getStatus())
                .adminResponse(c.getAdminResponse())
                .resolvedAt(c.getResolvedAt())
                .createdAt(c.getCreatedAt())
                .build();
    }
}
