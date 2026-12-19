package com.instantfoods.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PaymentFailureRequest {
    @NotNull(message = "Order ID is required")
    private Long orderId;

    private String razorpayOrderId;
    private String reason;
}
