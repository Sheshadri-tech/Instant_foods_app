package com.instantfoods.dto;

import com.instantfoods.enums.ApprovalStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RestaurantApprovalRequest {
    @NotNull(message = "Approval status is required")
    private ApprovalStatus approvalStatus;
}
