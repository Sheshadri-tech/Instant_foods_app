package com.instantfoods.dto;

import lombok.Data;

@Data
public class ModerateReviewRequest {
    private boolean approved;
    private String adminReply;
}
