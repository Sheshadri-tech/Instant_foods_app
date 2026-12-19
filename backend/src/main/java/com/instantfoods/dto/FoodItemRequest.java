package com.instantfoods.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class FoodItemRequest {
    @NotNull(message = "Restaurant ID is required")
    private Long restaurantId;

    @NotNull(message = "Category ID is required")
    private Long categoryId;

    @NotBlank(message = "Food name is required")
    @Size(max = 150)
    private String name;

    @Size(max = 1000)
    private String description;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "1.00", message = "Price must be at least 1.00")
    private BigDecimal price;

    private String imageUrl;
    private boolean vegetarian = true;
    private boolean available = true;

    @NotNull(message = "Stock quantity is required")
    @Min(value = 0, message = "Stock cannot be negative")
    private Integer stockQuantity = 50;

    @Min(value = 1)
    @Max(value = 120)
    private Integer preparationTimeMinutes = 15;

    private boolean recommended = false;
}
