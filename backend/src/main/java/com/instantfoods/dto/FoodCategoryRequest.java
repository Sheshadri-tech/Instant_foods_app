package com.instantfoods.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class FoodCategoryRequest {
    @NotBlank(message = "Category name is required")
    @Size(max = 100)
    private String name;

    @Size(max = 500)
    private String description;

    private String imageUrl;
    private Long restaurantId;
    private Integer displayOrder = 0;
    private boolean active = true;
}
