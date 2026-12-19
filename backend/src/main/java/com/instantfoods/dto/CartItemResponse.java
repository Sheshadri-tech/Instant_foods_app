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
public class CartItemResponse {
    private Long id;
    private Long foodItemId;
    private String foodName;
    private String imageUrl;
    private boolean vegetarian;
    private boolean available;
    private BigDecimal unitPrice;
    private Integer quantity;
    private BigDecimal lineTotal;
}
