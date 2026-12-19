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
public class AddressResponse {
    private Long id;
    private String label;
    private String streetAddress;
    private String apartment;
    private String city;
    private String state;
    private String postalCode;
    private String landmark;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private boolean isDefault;
    private LocalDateTime createdAt;
}
