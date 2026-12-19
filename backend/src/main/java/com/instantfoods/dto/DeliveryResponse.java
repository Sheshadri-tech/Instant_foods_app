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

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeliveryResponse {
    private Long id;
    private Long orderId;
    private String orderNumber;
    private OrderStatus orderStatus;
    private DeliveryStatus status;
    private Long deliveryPartnerId;
    private String deliveryPartnerName;
    private String deliveryPartnerPhone;
    private Long restaurantId;
    private String restaurantName;
    private String restaurantAddress;
    private String restaurantPhone;
    private String customerName;
    private String customerPhone;
    private String deliveryAddressSnapshot;
    private PaymentMethod paymentMethod;
    private PaymentStatus paymentStatus;
    private BigDecimal orderTotalAmount;
    private BigDecimal deliveryFeeEarning;
    private LocalDateTime assignedAt;
    private LocalDateTime acceptedAt;
    private LocalDateTime pickedUpAt;
    private LocalDateTime deliveredAt;
    private String notes;
}
