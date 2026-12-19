package com.instantfoods.service;

import com.instantfoods.dto.AuthResponse;
import com.instantfoods.dto.LoginRequest;
import com.instantfoods.dto.RefreshTokenRequest;
import com.instantfoods.dto.RegisterRequest;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    AuthResponse refreshToken(RefreshTokenRequest request);
    void logout(String accessToken, String refreshToken);
}
