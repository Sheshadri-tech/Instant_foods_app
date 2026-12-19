package com.instantfoods.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class AddressRequest {
    @NotBlank(message = "Label is required (e.g., Home, Work)")
    private String label;

    @NotBlank(message = "Street address is required")
    private String streetAddress;

    private String apartment;

    @NotBlank(message = "City is required")
    private String city;

    @NotBlank(message = "State is required")
    private String state;

    @NotBlank(message = "Postal code is required")
    private String postalCode;

    private String landmark;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private boolean isDefault;
}
