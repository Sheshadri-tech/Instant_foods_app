package com.instantfoods.service.impl;

import com.instantfoods.dto.*;
import com.instantfoods.entity.Delivery;
import com.instantfoods.entity.DeliveryPartner;
import com.instantfoods.entity.Orders;
import com.instantfoods.enums.*;
import com.instantfoods.exception.BadRequestException;
import com.instantfoods.exception.ForbiddenException;
import com.instantfoods.exception.ResourceNotFoundException;
import com.instantfoods.repository.DeliveryPartnerRepository;
import com.instantfoods.repository.DeliveryRepository;
import com.instantfoods.repository.OrdersRepository;
import com.instantfoods.service.DeliveryService;
import com.instantfoods.service.NotificationService;
import com.instantfoods.util.DtoMapper;
import com.instantfoods.util.OrderStateMachine;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DeliveryServiceImpl implements DeliveryService {

    private final DeliveryPartnerRepository partnerRepository;
    private final DeliveryRepository deliveryRepository;
    private final OrdersRepository ordersRepository;
    private final NotificationService notificationService;

    @Override
    @Transactional(readOnly = true)
    public DeliveryPartnerResponse getMyProfile(Long userId) {
        return DtoMapper.toDeliveryPartnerResponse(findPartnerByUser(userId));
    }

    @Override
    @Transactional
    public DeliveryPartnerResponse updateMyProfile(Long userId, DeliveryPartnerProfileRequest request) {
        DeliveryPartner partner = findPartnerByUser(userId);
        partner.setVehicleType(request.getVehicleType().trim());
        partner.setVehicleNumber(request.getVehicleNumber().trim());
        partner.setLicenseNumber(request.getLicenseNumber().trim());
        partner.setCurrentLocation(request.getCurrentLocation());
        return DtoMapper.toDeliveryPartnerResponse(partnerRepository.save(partner));
    }

    @Override
    @Transactional
    public DeliveryPartnerResponse toggleAvailability(Long userId, boolean available) {
        DeliveryPartner partner = findPartnerByUser(userId);
        partner.setAvailable(available);
        return DtoMapper.toDeliveryPartnerResponse(partnerRepository.save(partner));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeliveryResponse> getAssignedDeliveries(Long userId) {
        DeliveryPartner partner = findPartnerByUser(userId);
        List<DeliveryStatus> activeStatuses = List.of(
                DeliveryStatus.ASSIGNED,
                DeliveryStatus.ACCEPTED,
                DeliveryStatus.PICKED_UP,
                DeliveryStatus.OUT_FOR_DELIVERY
        );
        return deliveryRepository.findByDeliveryPartnerIdAndStatusInOrderByCreatedAtDesc(partner.getId(), activeStatuses)
                .stream()
                .map(DtoMapper::toDeliveryResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DeliveryResponse getDeliveryById(Long userId, Long deliveryId) {
        Delivery delivery = findOwnedDelivery(userId, deliveryId);
        return DtoMapper.toDeliveryResponse(delivery);
    }

    @Override
    @Transactional
    public DeliveryResponse acceptDelivery(Long userId, Long deliveryId) {
        Delivery delivery = findOwnedDelivery(userId, deliveryId);
        if (delivery.getStatus() != DeliveryStatus.ASSIGNED) {
            throw new BadRequestException("Delivery cannot be accepted in status " + delivery.getStatus());
        }
        delivery.setStatus(DeliveryStatus.ACCEPTED);
        delivery.setAcceptedAt(LocalDateTime.now());
        Delivery saved = deliveryRepository.save(delivery);

        Orders order = saved.getOrder();
        notificationService.sendToUser(
                order.getCustomer(),
                "Delivery Partner Assigned",
                delivery.getDeliveryPartner().getUser().getFullName() + " accepted your delivery for order " + order.getOrderNumber() + ".",
                NotificationType.DELIVERY_ASSIGNED,
                order.getId()
        );
        notificationService.publishOrderUpdate(DtoMapper.toOrderResponse(order, false));

        return DtoMapper.toDeliveryResponse(saved);
    }

    @Override
    @Transactional
    public DeliveryResponse updateDeliveryStatus(Long userId, Long deliveryId, UpdateDeliveryStatusRequest request) {
        Delivery delivery = findOwnedDelivery(userId, deliveryId);
        DeliveryStatus target = request.getStatus();
        Orders order = delivery.getOrder();

        if (target == DeliveryStatus.PICKED_UP || target == DeliveryStatus.OUT_FOR_DELIVERY) {
            if (delivery.getStatus() != DeliveryStatus.ASSIGNED &&
                    delivery.getStatus() != DeliveryStatus.ACCEPTED &&
                    delivery.getStatus() != DeliveryStatus.PICKED_UP) {
                throw new BadRequestException("Invalid delivery transition from " + delivery.getStatus() + " to " + target);
            }
            if (order.getStatus() != OrderStatus.READY_FOR_PICKUP && order.getStatus() != OrderStatus.OUT_FOR_DELIVERY) {
                throw new BadRequestException("Order must be READY_FOR_PICKUP before pickup");
            }

            delivery.setStatus(DeliveryStatus.OUT_FOR_DELIVERY);
            if (delivery.getAcceptedAt() == null) {
                delivery.setAcceptedAt(LocalDateTime.now());
            }
            if (delivery.getPickedUpAt() == null) {
                delivery.setPickedUpAt(LocalDateTime.now());
            }
            if (order.getStatus() == OrderStatus.READY_FOR_PICKUP) {
                OrderStateMachine.validateTransition(order.getStatus(), OrderStatus.OUT_FOR_DELIVERY);
                order.setStatus(OrderStatus.OUT_FOR_DELIVERY);
                ordersRepository.save(order);
            }

            notificationService.sendToUser(
                    order.getCustomer(),
                    "Order Out for Delivery",
                    "Your order " + order.getOrderNumber() + " has been picked up and is on the way!",
                    NotificationType.DELIVERY_PICKED_UP,
                    order.getId()
            );
        } else if (target == DeliveryStatus.DELIVERED) {
            if (delivery.getStatus() != DeliveryStatus.OUT_FOR_DELIVERY && delivery.getStatus() != DeliveryStatus.PICKED_UP) {
                throw new BadRequestException("Order must be picked up before marking as delivered");
            }
            OrderStateMachine.validateTransition(order.getStatus(), OrderStatus.DELIVERED);

            LocalDateTime now = LocalDateTime.now();
            delivery.setStatus(DeliveryStatus.DELIVERED);
            delivery.setDeliveredAt(now);

            order.setStatus(OrderStatus.DELIVERED);
            order.setDeliveredAt(now);

            if (order.getPaymentMethod() == PaymentMethod.COD && order.getPaymentStatus() == PaymentStatus.PENDING) {
                order.setPaymentStatus(PaymentStatus.COMPLETED);
                if (order.getPayment() != null) {
                    order.getPayment().setPaymentStatus(PaymentStatus.COMPLETED);
                    order.getPayment().setPaidAt(now);
                }
            }
            ordersRepository.save(order);

            DeliveryPartner partner = delivery.getDeliveryPartner();
            partner.setCompletedDeliveries(partner.getCompletedDeliveries() + 1);
            partner.setTotalEarnings(partner.getTotalEarnings().add(delivery.getDeliveryFeeEarning()));
            partnerRepository.save(partner);

            notificationService.sendToUser(
                    order.getCustomer(),
                    "Order Delivered",
                    "Your order " + order.getOrderNumber() + " has been delivered. Enjoy your meal!",
                    NotificationType.ORDER_DELIVERED,
                    order.getId()
            );
        } else {
            throw new BadRequestException("Unsupported delivery status transition: " + target);
        }

        if (request.getNotes() != null) {
            delivery.setNotes(request.getNotes());
        }

        Delivery saved = deliveryRepository.save(delivery);
        notificationService.publishOrderUpdate(DtoMapper.toOrderResponse(order, false));
        notificationService.publishRestaurantOrder(order.getRestaurant().getId(), DtoMapper.toOrderResponse(order, false));
        return DtoMapper.toDeliveryResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<DeliveryResponse> getDeliveryHistory(Long userId, int page, int size) {
        DeliveryPartner partner = findPartnerByUser(userId);
        Page<DeliveryResponse> history = deliveryRepository
                .findByDeliveryPartnerIdAndStatusOrderByDeliveredAtDesc(partner.getId(), DeliveryStatus.DELIVERED, PageRequest.of(page, size))
                .map(DtoMapper::toDeliveryResponse);
        return PagedResponse.from(history);
    }

    private DeliveryPartner findPartnerByUser(Long userId) {
        return partnerRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery partner profile not found"));
    }

    private Delivery findOwnedDelivery(Long userId, Long deliveryId) {
        Delivery delivery = deliveryRepository.findDetailedById(deliveryId)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery not found"));
        if (delivery.getDeliveryPartner() == null || !delivery.getDeliveryPartner().getUser().getId().equals(userId)) {
            throw new ForbiddenException("You can only access deliveries assigned to you");
        }
        return delivery;
    }
}
