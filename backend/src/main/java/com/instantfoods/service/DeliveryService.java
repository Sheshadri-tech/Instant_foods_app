package com.instantfoods.service;

import com.instantfoods.dto.*;

import java.util.List;

public interface DeliveryService {
    DeliveryPartnerResponse getMyProfile(Long userId);
    DeliveryPartnerResponse updateMyProfile(Long userId, DeliveryPartnerProfileRequest request);
    DeliveryPartnerResponse toggleAvailability(Long userId, boolean available);
    List<DeliveryResponse> getAssignedDeliveries(Long userId);
    DeliveryResponse getDeliveryById(Long userId, Long deliveryId);
    DeliveryResponse acceptDelivery(Long userId, Long deliveryId);
    DeliveryResponse updateDeliveryStatus(Long userId, Long deliveryId, UpdateDeliveryStatusRequest request);
    PagedResponse<DeliveryResponse> getDeliveryHistory(Long userId, int page, int size);
}
