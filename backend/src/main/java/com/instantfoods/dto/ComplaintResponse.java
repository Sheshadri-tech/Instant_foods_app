package com.instantfoods.dto;

import com.instantfoods.enums.ComplaintStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComplaintResponse {
    private Long id;
    private Long userId;
    private String userName;
    private String userEmail;
    private Long orderId;
    private String orderNumber;
    private String subject;
    private String description;
    private ComplaintStatus status;
    private String adminResponse;
    private LocalDateTime resolvedAt;
    private LocalDateTime createdAt;
}
