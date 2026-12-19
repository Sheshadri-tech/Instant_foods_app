package com.instantfoods.dto;

import com.instantfoods.enums.DeliveryStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateDeliveryStatusRequest {
    @NotNull(message = "Delivery status is required")
    private DeliveryStatus status;
    private String notes;
}
