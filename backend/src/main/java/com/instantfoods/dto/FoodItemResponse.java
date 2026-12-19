package com.instantfoods.dto;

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
public class FoodItemResponse {
    private Long id;
    private Long restaurantId;
    private String restaurantName;
    private boolean restaurantOpen;
    private Long categoryId;
    private String categoryName;
    private String name;
    private String description;
    private BigDecimal price;
    private String imageUrl;
    private boolean vegetarian;
    private boolean available;
    private Integer stockQuantity;
    private Integer preparationTimeMinutes;
    private boolean recommended;
    private boolean active;
    private LocalDateTime createdAt;
}
