package com.instantfoods.dto;

import com.instantfoods.enums.ApprovalStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RestaurantResponse {
    private Long id;
    private Long ownerId;
    private String ownerName;
    private String name;
    private String description;
    private String cuisineType;
    private String phone;
    private String email;
    private String address;
    private String city;
    private String state;
    private String postalCode;
    private String imageUrl;
    private LocalTime openingTime;
    private LocalTime closingTime;
    private BigDecimal deliveryFee;
    private BigDecimal minOrderAmount;
    private Integer avgPrepTimeMinutes;
    private BigDecimal averageRating;
    private Integer totalReviews;
    private boolean isOpen;
    private ApprovalStatus approvalStatus;
    private boolean active;
    private LocalDateTime createdAt;
}
