package com.instantfoods.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentCreateResponse {
    private Long paymentId;
    private Long orderId;
    private String orderNumber;
    private String razorpayOrderId;
    private String razorpayKeyId;
    private BigDecimal amount;
    private long amountInPaise;
    private String currency;
    private boolean testMode;
}
