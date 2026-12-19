package com.instantfoods.service;

import com.instantfoods.dto.NotificationResponse;
import com.instantfoods.dto.OrderResponse;
import com.instantfoods.dto.PagedResponse;
import com.instantfoods.entity.User;
import com.instantfoods.enums.NotificationType;

public interface NotificationService {
    NotificationResponse sendToUser(User user, String title, String message, NotificationType type, Long referenceId);
    void publishOrderUpdate(OrderResponse orderResponse);
    void publishRestaurantOrder(Long restaurantId, OrderResponse orderResponse);
    void publishDeliveryUpdate(Long deliveryPartnerId, Object payload);
    PagedResponse<NotificationResponse> getMyNotifications(Long userId, int page, int size);
    long getUnreadCount(Long userId);
    NotificationResponse markAsRead(Long userId, Long notificationId);
    void markAllAsRead(Long userId);
}
