package com.instantfoods.dto;

import com.instantfoods.enums.DeliveryStatus;
import com.instantfoods.enums.OrderStatus;
import com.instantfoods.enums.PaymentMethod;
import com.instantfoods.enums.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {
    private Long id;
    private String orderNumber;
    private Long customerId;
    private String customerName;
    private String customerPhone;
    private Long restaurantId;
    private String restaurantName;
    private String restaurantAddress;
    private String restaurantPhone;
    private String deliveryAddressSnapshot;
    private String deliveryStreet;
    private String deliveryCity;
    private String deliveryState;
    private String deliveryPostalCode;
    private String deliveryPhone;
    private OrderStatus status;
    private PaymentMethod paymentMethod;
    private PaymentStatus paymentStatus;
    private BigDecimal subtotal;
    private BigDecimal deliveryFee;
    private BigDecimal taxAmount;
    private BigDecimal discountAmount;
    private BigDecimal totalAmount;
    private String couponCode;
    private String specialInstructions;
    private String rejectionReason;
    private String cancellationReason;
    private LocalDateTime estimatedDeliveryTime;
    private LocalDateTime deliveredAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<OrderItemResponse> items;
    private Long deliveryId;
    private DeliveryStatus deliveryStatus;
    private String deliveryPartnerName;
    private String deliveryPartnerPhone;
    private boolean reviewed;
}
