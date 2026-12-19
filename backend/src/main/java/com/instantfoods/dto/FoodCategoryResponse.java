package com.instantfoods.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FoodCategoryResponse {
    private Long id;
    private String name;
    private String description;
    private String imageUrl;
    private Long restaurantId;
    private String restaurantName;
    private boolean active;
    private Integer displayOrder;
}
