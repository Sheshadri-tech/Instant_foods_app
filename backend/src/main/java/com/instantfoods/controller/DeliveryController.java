package com.instantfoods.controller;

import com.instantfoods.dto.*;
import com.instantfoods.security.SecurityUtils;
import com.instantfoods.service.DeliveryService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/delivery")
@RequiredArgsConstructor
@PreAuthorize("hasRole('DELIVERY_PARTNER')")
@Tag(name = "Delivery Partner", description = "Delivery assignments, status updates, availability, and earnings")
public class DeliveryController {

    private final DeliveryService deliveryService;

    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<DeliveryPartnerResponse>> getProfile() {
        return ResponseEntity.ok(ApiResponse.ok(deliveryService.getMyProfile(SecurityUtils.getCurrentUserId())));
    }

    @PutMapping("/profile")
    public ResponseEntity<ApiResponse<DeliveryPartnerResponse>> updateProfile(
            @Valid @RequestBody DeliveryPartnerProfileRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Delivery profile updated",
                deliveryService.updateMyProfile(SecurityUtils.getCurrentUserId(), request)));
    }

    @PatchMapping("/availability")
    public ResponseEntity<ApiResponse<DeliveryPartnerResponse>> toggleAvailability(@RequestBody Map<String, Boolean> body) {
        boolean available = Boolean.TRUE.equals(body.get("available"));
        return ResponseEntity.ok(ApiResponse.ok("Availability updated",
                deliveryService.toggleAvailability(SecurityUtils.getCurrentUserId(), available)));
    }

    @GetMapping("/assigned")
    public ResponseEntity<ApiResponse<List<DeliveryResponse>>> getAssignedDeliveries() {
        return ResponseEntity.ok(ApiResponse.ok(deliveryService.getAssignedDeliveries(SecurityUtils.getCurrentUserId())));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DeliveryResponse>> getDeliveryById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(deliveryService.getDeliveryById(SecurityUtils.getCurrentUserId(), id)));
    }

    @PostMapping("/{id}/accept")
    public ResponseEntity<ApiResponse<DeliveryResponse>> acceptDelivery(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Delivery accepted",
                deliveryService.acceptDelivery(SecurityUtils.getCurrentUserId(), id)));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<DeliveryResponse>> updateDeliveryStatus(
            @PathVariable Long id, @Valid @RequestBody UpdateDeliveryStatusRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Delivery status updated",
                deliveryService.updateDeliveryStatus(SecurityUtils.getCurrentUserId(), id, request)));
    }

    @GetMapping("/history")
    public ResponseEntity<ApiResponse<PagedResponse<DeliveryResponse>>> getDeliveryHistory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size) {
        return ResponseEntity.ok(ApiResponse.ok(
                deliveryService.getDeliveryHistory(SecurityUtils.getCurrentUserId(), page, size)));
    }
}
