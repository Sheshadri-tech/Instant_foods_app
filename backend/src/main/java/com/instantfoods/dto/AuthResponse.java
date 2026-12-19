package com.instantfoods.dto;

import com.instantfoods.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {
    private String accessToken;
    private String refreshToken;
    @Builder.Default
    private String tokenType = "Bearer";
    private long expiresInMs;
    private UserResponse user;
    private String redirectPath;

    public static String resolveRedirectPath(Role role) {
        return switch (role) {
            case CUSTOMER -> "/";
            case RESTAURANT_OWNER -> "/restaurant/dashboard";
            case DELIVERY_PARTNER -> "/delivery/dashboard";
            case ADMIN -> "/admin/dashboard";
        };
    }
}
