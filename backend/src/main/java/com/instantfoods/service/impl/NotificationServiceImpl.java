package com.instantfoods.service.impl;

import com.instantfoods.dto.NotificationResponse;
import com.instantfoods.dto.OrderResponse;
import com.instantfoods.dto.PagedResponse;
import com.instantfoods.entity.Notification;
import com.instantfoods.entity.User;
import com.instantfoods.enums.NotificationType;
import com.instantfoods.exception.ResourceNotFoundException;
import com.instantfoods.repository.NotificationRepository;
import com.instantfoods.service.NotificationService;
import com.instantfoods.util.DtoMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final SimpMessagingTemplate messagingTemplate;

    @Override
    @Transactional
    public NotificationResponse sendToUser(User user, String title, String message, NotificationType type, Long referenceId) {
        Notification notification = Notification.builder()
                .user(user)
                .title(title)
                .message(message)
                .type(type)
                .referenceId(referenceId)
                .isRead(false)
                .build();
        Notification saved = notificationRepository.save(notification);
        NotificationResponse response = DtoMapper.toNotificationResponse(saved);

        try {
            messagingTemplate.convertAndSend("/topic/customers/" + user.getId() + "/notifications", response);
        } catch (Exception ex) {
            log.warn("WebSocket push failed for user {}: {}", user.getId(), ex.getMessage());
        }
        return response;
    }

    @Override
    public void publishOrderUpdate(OrderResponse orderResponse) {
        try {
            messagingTemplate.convertAndSend("/topic/orders/" + orderResponse.getId(), orderResponse);
        } catch (Exception ex) {
            log.warn("WebSocket order update push failed for order {}: {}", orderResponse.getId(), ex.getMessage());
        }
    }

    @Override
    public void publishRestaurantOrder(Long restaurantId, OrderResponse orderResponse) {
        try {
            messagingTemplate.convertAndSend("/topic/restaurants/" + restaurantId + "/orders", orderResponse);
        } catch (Exception ex) {
            log.warn("WebSocket restaurant order push failed for restaurant {}: {}", restaurantId, ex.getMessage());
        }
    }

    @Override
    public void publishDeliveryUpdate(Long deliveryPartnerId, Object payload) {
        if (deliveryPartnerId == null) {
            return;
        }
        try {
            messagingTemplate.convertAndSend("/topic/delivery/" + deliveryPartnerId + "/updates", payload);
        } catch (Exception ex) {
            log.warn("WebSocket delivery push failed for partner {}: {}", deliveryPartnerId, ex.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<NotificationResponse> getMyNotifications(Long userId, int page, int size) {
        Page<NotificationResponse> result = notificationRepository
                .findByUserIdOrderByCreatedAtDesc(userId, PageRequest.of(page, size))
                .map(DtoMapper::toNotificationResponse);
        return PagedResponse.from(result);
    }

    @Override
    @Transactional(readOnly = true)
    public long getUnreadCount(Long userId) {
        return notificationRepository.countByUserIdAndIsReadFalse(userId);
    }

    @Override
    @Transactional
    public NotificationResponse markAsRead(Long userId, Long notificationId) {
        Notification notification = notificationRepository.findByIdAndUserId(notificationId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));
        notification.setRead(true);
        return DtoMapper.toNotificationResponse(notificationRepository.save(notification));
    }

    @Override
    @Transactional
    public void markAllAsRead(Long userId) {
        notificationRepository.markAllAsReadByUserId(userId);
    }
}
