package com.instantfoods.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CouponValidateRequest {
    @NotBlank(message = "Coupon code is required")
    private String code;

    private BigDecimal orderSubtotal;
}
