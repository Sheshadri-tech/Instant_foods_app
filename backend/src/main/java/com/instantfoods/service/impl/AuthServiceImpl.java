package com.instantfoods.service.impl;

import com.instantfoods.dto.AuthResponse;
import com.instantfoods.dto.LoginRequest;
import com.instantfoods.dto.RefreshTokenRequest;
import com.instantfoods.dto.RegisterRequest;
import com.instantfoods.entity.*;
import com.instantfoods.enums.Role;
import com.instantfoods.exception.BadRequestException;
import com.instantfoods.exception.ConflictException;
import com.instantfoods.exception.UnauthorizedException;
import com.instantfoods.repository.*;
import com.instantfoods.security.CustomUserDetails;
import com.instantfoods.security.JwtTokenProvider;
import com.instantfoods.service.AuthService;
import com.instantfoods.util.DtoMapper;
import com.instantfoods.util.HashUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final AddressRepository addressRepository;
    private final DeliveryPartnerRepository deliveryPartnerRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final RevokedTokenRepository revokedTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;

    @Value("${app.jwt.refresh-expiration-ms:604800000}")
    private long refreshExpirationMs;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (request.getRole() == Role.ADMIN) {
            throw new BadRequestException("Public registration is not permitted for ADMIN role");
        }
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new BadRequestException("Password and confirm password do not match");
        }
        if (userRepository.existsByEmailIgnoreCase(request.getEmail().trim())) {
            throw new ConflictException("An account with this email already exists");
        }
        if (userRepository.existsByPhone(request.getPhone().trim())) {
            throw new ConflictException("An account with this phone number already exists");
        }

        User user = User.builder()
                .fullName(request.getFullName().trim())
                .email(request.getEmail().trim().toLowerCase())
                .phone(request.getPhone().trim())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .active(true)
                .build();

        User savedUser = userRepository.save(user);

        if (StringUtils.hasText(request.getStreetAddress()) &&
                StringUtils.hasText(request.getCity()) &&
                StringUtils.hasText(request.getState()) &&
                StringUtils.hasText(request.getPostalCode())) {
            Address address = Address.builder()
                    .user(savedUser)
                    .label(StringUtils.hasText(request.getAddressLabel()) ? request.getAddressLabel().trim() : "Home")
                    .streetAddress(request.getStreetAddress().trim())
                    .apartment(request.getApartment())
                    .city(request.getCity().trim())
                    .state(request.getState().trim())
                    .postalCode(request.getPostalCode().trim())
                    .landmark(request.getLandmark())
                    .isDefault(true)
                    .build();
            addressRepository.save(address);
        }

        if (savedUser.getRole() == Role.DELIVERY_PARTNER) {
            DeliveryPartner partner = DeliveryPartner.builder()
                    .user(savedUser)
                    .vehicleType(StringUtils.hasText(request.getVehicleType()) ? request.getVehicleType().trim() : "Motorcycle")
                    .vehicleNumber(StringUtils.hasText(request.getVehicleNumber()) ? request.getVehicleNumber().trim() : "PENDING")
                    .licenseNumber(StringUtils.hasText(request.getLicenseNumber()) ? request.getLicenseNumber().trim() : "PENDING")
                    .available(true)
                    .verified(true)
                    .build();
            deliveryPartnerRepository.save(partner);
        }

        return issueTokens(savedUser);
    }

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail().trim().toLowerCase(), request.getPassword())
        );
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        User user = userRepository.findById(userDetails.getId())
                .orElseThrow(() -> new UnauthorizedException("User account not found"));

        return issueTokens(user);
    }

    @Override
    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        RefreshToken stored = refreshTokenRepository.findByToken(request.getRefreshToken().trim())
                .orElseThrow(() -> new UnauthorizedException("Invalid refresh token"));

        if (stored.isRevoked() || stored.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new UnauthorizedException("Refresh token has expired or been revoked");
        }
        User user = stored.getUser();
        if (!user.isActive()) {
            throw new UnauthorizedException("Account is deactivated");
        }

        stored.setRevoked(true);
        refreshTokenRepository.save(stored);
        return issueTokens(user);
    }

    @Override
    @Transactional
    public void logout(String accessToken, String refreshToken) {
        if (StringUtils.hasText(accessToken) && jwtTokenProvider.validateToken(accessToken)) {
            String hash = HashUtil.sha256Hex(accessToken);
            if (!revokedTokenRepository.existsByTokenHash(hash)) {
                revokedTokenRepository.save(RevokedToken.builder()
                        .tokenHash(hash)
                        .expiresAt(jwtTokenProvider.getExpirationFromToken(accessToken))
                        .build());
            }
            Long userId = jwtTokenProvider.getUserIdFromToken(accessToken);
            if (userId != null) {
                refreshTokenRepository.revokeAllByUserId(userId);
            }
        }
        if (StringUtils.hasText(refreshToken)) {
            refreshTokenRepository.findByToken(refreshToken.trim()).ifPresent(rt -> {
                rt.setRevoked(true);
                refreshTokenRepository.save(rt);
            });
        }
    }

    private AuthResponse issueTokens(User user) {
        String accessToken = jwtTokenProvider.generateAccessToken(user.getId(), user.getEmail(), user.getRole());
        String refreshTokenStr = UUID.randomUUID().toString() + "-" + UUID.randomUUID();

        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .token(refreshTokenStr)
                .expiryDate(LocalDateTime.now().plusNanos(refreshExpirationMs * 1_000_000L))
                .revoked(false)
                .build();
        refreshTokenRepository.save(refreshToken);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshTokenStr)
                .tokenType("Bearer")
                .expiresInMs(jwtTokenProvider.getAccessExpirationMs())
                .user(DtoMapper.toUserResponse(user))
                .redirectPath(AuthResponse.resolveRedirectPath(user.getRole()))
                .build();
    }
}
