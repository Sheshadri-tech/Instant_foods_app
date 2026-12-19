package com.instantfoods.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AssignDeliveryRequest {
    @NotNull(message = "Delivery partner ID is required")
    private Long deliveryPartnerId;
}
