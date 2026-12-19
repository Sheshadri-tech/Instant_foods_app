package com.instantfoods.controller;

import com.instantfoods.dto.*;
import com.instantfoods.enums.Role;
import com.instantfoods.security.CustomUserDetails;
import com.instantfoods.security.SecurityUtils;
import com.instantfoods.service.PaymentService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Tag(name = "Payments", description = "Razorpay test-mode payment creation, HMAC signature verification, and refunds")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/create")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<PaymentCreateResponse>> createPaymentOrder(
            @Valid @RequestBody PaymentCreateRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Payment order created",
                paymentService.createPaymentOrder(SecurityUtils.getCurrentUserId(), request)));
    }

    @PostMapping("/verify")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<PaymentResponse>> verifyPayment(
            @Valid @RequestBody PaymentVerifyRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Payment verified successfully",
                paymentService.verifyPayment(SecurityUtils.getCurrentUserId(), request)));
    }

    @PostMapping("/failure")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<PaymentResponse>> recordFailure(
            @Valid @RequestBody PaymentFailureRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Payment failure recorded",
                paymentService.recordPaymentFailure(SecurityUtils.getCurrentUserId(), request)));
    }

    @PostMapping("/{id}/refund")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PaymentResponse>> refundPayment(
            @PathVariable Long id, @Valid @RequestBody RefundRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Refund processed",
                paymentService.refundPayment(id, request)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPaymentById(@PathVariable Long id) {
        CustomUserDetails user = SecurityUtils.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok(
                paymentService.getPaymentById(user.getId(), user.getRole() == Role.ADMIN, id)));
    }
}
