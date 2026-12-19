package com.instantfoods.service.impl;

import com.instantfoods.dto.*;
import com.instantfoods.entity.*;
import com.instantfoods.enums.*;
import com.instantfoods.exception.BadRequestException;
import com.instantfoods.exception.ForbiddenException;
import com.instantfoods.exception.ResourceNotFoundException;
import com.instantfoods.repository.*;
import com.instantfoods.service.CouponService;
import com.instantfoods.service.NotificationService;
import com.instantfoods.service.OrderService;
import com.instantfoods.util.DtoMapper;
import com.instantfoods.util.OrderStateMachine;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private static final BigDecimal TAX_RATE = new BigDecimal("0.05");

    private final OrdersRepository ordersRepository;
    private final CartRepository cartRepository;
    private final AddressRepository addressRepository;
    private final FoodItemRepository foodItemRepository;
    private final CouponRepository couponRepository;
    private final CouponUsageRepository couponUsageRepository;
    private final DeliveryPartnerRepository deliveryPartnerRepository;
    private final DeliveryRepository deliveryRepository;
    private final ReviewRepository reviewRepository;
    private final CouponService couponService;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public OrderResponse placeOrder(Long customerId, PlaceOrderRequest request) {
        Cart cart = cartRepository.findByUserId(customerId)
                .orElseThrow(() -> new BadRequestException("Your cart is empty"));

        if (cart.getItems().isEmpty() || cart.getRestaurant() == null) {
            throw new BadRequestException("Your cart is empty");
        }

        Restaurant restaurant = cart.getRestaurant();
        if (!restaurant.isActive() || restaurant.getApprovalStatus() != ApprovalStatus.APPROVED) {
            throw new BadRequestException("Restaurant is not available for orders");
        }
        if (!restaurant.isOpen()) {
            throw new BadRequestException("Restaurant is currently closed");
        }

        Address address = addressRepository.findByIdAndUserId(request.getAddressId(), customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery address not found"));

        User customer = cart.getUser();

        // Validate every cart item against authoritative DB records and compute subtotal
        BigDecimal subtotal = BigDecimal.ZERO;
        for (CartItem ci : cart.getItems()) {
            FoodItem food = foodItemRepository.findById(ci.getFoodItem().getId())
                    .filter(FoodItem::isActive)
                    .orElseThrow(() -> new BadRequestException("Food item no longer exists: " + ci.getFoodItem().getName()));

            if (!food.isAvailable() || food.getStockQuantity() < ci.getQuantity()) {
                throw new BadRequestException("Item unavailable or insufficient stock: " + food.getName());
            }
            BigDecimal lineTotal = food.getPrice().multiply(BigDecimal.valueOf(ci.getQuantity()));
            subtotal = subtotal.add(lineTotal);
        }
        subtotal = subtotal.setScale(2, RoundingMode.HALF_UP);

        if (subtotal.compareTo(restaurant.getMinOrderAmount()) < 0) {
            throw new BadRequestException("Minimum order amount for " + restaurant.getName()
                    + " is Rs." + restaurant.getMinOrderAmount());
        }

        BigDecimal deliveryFee = restaurant.getDeliveryFee().setScale(2, RoundingMode.HALF_UP);
        BigDecimal taxAmount = subtotal.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);

        String couponCode = StringUtils.hasText(request.getCouponCode())
                ? request.getCouponCode().trim().toUpperCase()
                : cart.getCouponCode();

        BigDecimal discountAmount = BigDecimal.ZERO;
        Coupon appliedCoupon = null;
        if (StringUtils.hasText(couponCode)) {
            discountAmount = couponService.calculateAndValidateDiscount(couponCode, customerId, subtotal);
            appliedCoupon = couponRepository.findByCodeIgnoreCase(couponCode)
                    .orElseThrow(() -> new BadRequestException("Invalid coupon"));
        }

        BigDecimal totalAmount = subtotal.add(deliveryFee).add(taxAmount).subtract(discountAmount);
        if (totalAmount.compareTo(BigDecimal.ZERO) < 0) {
            totalAmount = BigDecimal.ZERO;
        }
        totalAmount = totalAmount.setScale(2, RoundingMode.HALF_UP);

        String addressSnapshot = formatAddress(address);
        String orderNumber = "IF-" + LocalDateTime.now().getYear() + "-"
                + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        Orders order = Orders.builder()
                .orderNumber(orderNumber)
                .customer(customer)
                .restaurant(restaurant)
                .deliveryAddressSnapshot(addressSnapshot)
                .deliveryStreet(address.getStreetAddress())
                .deliveryCity(address.getCity())
                .deliveryState(address.getState())
                .deliveryPostalCode(address.getPostalCode())
                .deliveryPhone(customer.getPhone())
                .status(OrderStatus.ORDER_PLACED)
                .paymentMethod(request.getPaymentMethod())
                .paymentStatus(PaymentStatus.PENDING)
                .subtotal(subtotal)
                .deliveryFee(deliveryFee)
                .taxAmount(taxAmount)
                .discountAmount(discountAmount)
                .totalAmount(totalAmount)
                .couponCode(appliedCoupon != null ? appliedCoupon.getCode() : null)
                .specialInstructions(request.getSpecialInstructions())
                .estimatedDeliveryTime(LocalDateTime.now().plusMinutes(restaurant.getAvgPrepTimeMinutes() + 20L))
                .build();

        for (CartItem ci : cart.getItems()) {
            FoodItem food = foodItemRepository.findById(ci.getFoodItem().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Food item not found"));

            int remainingStock = food.getStockQuantity() - ci.getQuantity();
            food.setStockQuantity(remainingStock);
            if (remainingStock <= 0) {
                food.setAvailable(false);
            }
            foodItemRepository.save(food);

            BigDecimal lineTotal = food.getPrice().multiply(BigDecimal.valueOf(ci.getQuantity())).setScale(2, RoundingMode.HALF_UP);
            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .foodItem(food)
                    .foodNameSnapshot(food.getName())
                    .unitPriceSnapshot(food.getPrice())
                    .quantity(ci.getQuantity())
                    .totalPrice(lineTotal)
                    .vegetarianSnapshot(food.isVegetarian())
                    .build();
            order.getItems().add(orderItem);
        }

        Payment payment = Payment.builder()
                .order(order)
                .paymentMethod(request.getPaymentMethod())
                .paymentStatus(PaymentStatus.PENDING)
                .amount(totalAmount)
                .currency("INR")
                .build();
        order.setPayment(payment);

        Orders savedOrder = ordersRepository.save(order);

        if (appliedCoupon != null) {
            appliedCoupon.setUsedCount(appliedCoupon.getUsedCount() + 1);
            couponRepository.save(appliedCoupon);
            couponUsageRepository.save(CouponUsage.builder()
                    .coupon(appliedCoupon)
                    .user(customer)
                    .order(savedOrder)
                    .build());
        }

        // Clear cart after successful order creation
        cart.getItems().clear();
        cart.setRestaurant(null);
        cart.setCouponCode(null);
        cartRepository.save(cart);

        OrderResponse response = DtoMapper.toOrderResponse(savedOrder, false);

        // Real-time notifications & MySQL notification persistence
        notificationService.sendToUser(
                customer,
                "Order Placed",
                "Your order " + savedOrder.getOrderNumber() + " has been placed at " + restaurant.getName() + ".",
                NotificationType.ORDER_PLACED,
                savedOrder.getId()
        );
        notificationService.sendToUser(
                restaurant.getOwner(),
                "New Incoming Order",
                "Order " + savedOrder.getOrderNumber() + " received for Rs." + savedOrder.getTotalAmount() + ".",
                NotificationType.ORDER_PLACED,
                savedOrder.getId()
        );
        notificationService.publishRestaurantOrder(restaurant.getId(), response);
        notificationService.publishOrderUpdate(response);

        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<OrderResponse> getMyOrders(Long customerId, int page, int size) {
        Page<OrderResponse> result = ordersRepository
                .findByCustomerIdOrderByCreatedAtDesc(customerId, PageRequest.of(page, size))
                .map(o -> DtoMapper.toOrderResponse(o, reviewRepository.existsByCustomerIdAndOrderId(customerId, o.getId())));
        return PagedResponse.from(result);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long userId, Role role, Long orderId) {
        Orders order = ordersRepository.findDetailedById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        verifyOrderAccess(userId, role, order);
        boolean reviewed = reviewRepository.existsByCustomerIdAndOrderId(order.getCustomer().getId(), order.getId());
        return DtoMapper.toOrderResponse(order, reviewed);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<OrderResponse> getRestaurantOrders(Long ownerId, Long restaurantId, OrderStatus status, int page, int size) {
        OrdersRepository repo = ordersRepository;
        Page<Orders> ordersPage = status != null
                ? repo.findByRestaurantIdAndStatusOrderByCreatedAtDesc(restaurantId, status, PageRequest.of(page, size))
                : repo.findByRestaurantIdOrderByCreatedAtDesc(restaurantId, PageRequest.of(page, size));

        if (!ordersPage.isEmpty()) {
            Restaurant r = ordersPage.getContent().get(0).getRestaurant();
            if (!r.getOwner().getId().equals(ownerId)) {
                throw new ForbiddenException("You do not own this restaurant");
            }
        }
        return PagedResponse.from(ordersPage.map(o -> DtoMapper.toOrderResponse(o, false)));
    }

    @Override
    @Transactional
    public OrderResponse updateOrderStatus(Long userId, Role role, Long orderId, UpdateOrderStatusRequest request) {
        Orders order = ordersRepository.findDetailedById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        OrderStatus targetStatus = request.getStatus();
        OrderStateMachine.validateTransition(order.getStatus(), targetStatus);

        if (role == Role.RESTAURANT_OWNER) {
            if (!order.getRestaurant().getOwner().getId().equals(userId)) {
                throw new ForbiddenException("You do not own this restaurant");
            }
            if (targetStatus != OrderStatus.ORDER_CONFIRMED
                    && targetStatus != OrderStatus.REJECTED
                    && targetStatus != OrderStatus.PREPARING
                    && targetStatus != OrderStatus.READY_FOR_PICKUP) {
                throw new ForbiddenException("Restaurant owners cannot set order status to " + targetStatus);
            }
        } else if (role == Role.DELIVERY_PARTNER) {
            if (order.getDelivery() == null || order.getDelivery().getDeliveryPartner() == null
                    || !order.getDelivery().getDeliveryPartner().getUser().getId().equals(userId)) {
                throw new ForbiddenException("You are not assigned to this order");
            }
            if (targetStatus != OrderStatus.OUT_FOR_DELIVERY && targetStatus != OrderStatus.DELIVERED) {
                throw new ForbiddenException("Delivery partners cannot set order status to " + targetStatus);
            }
        } else if (role != Role.ADMIN) {
            throw new ForbiddenException("You are not authorized to update order status");
        }

        if (targetStatus == OrderStatus.REJECTED) {
            if (!StringUtils.hasText(request.getReason())) {
                throw new BadRequestException("Rejection reason is required");
            }
            order.setRejectionReason(request.getReason().trim());
            restoreInventoryAndHandleRefund(order, "Order rejected by restaurant: " + request.getReason());
        }

        order.setStatus(targetStatus);

        if (targetStatus == OrderStatus.READY_FOR_PICKUP) {
            createOrAssignDelivery(order);
        } else if (targetStatus == OrderStatus.OUT_FOR_DELIVERY && order.getDelivery() != null) {
            order.getDelivery().setStatus(DeliveryStatus.OUT_FOR_DELIVERY);
            if (order.getDelivery().getPickedUpAt() == null) {
                order.getDelivery().setPickedUpAt(LocalDateTime.now());
            }
        } else if (targetStatus == OrderStatus.DELIVERED) {
            handleDeliveryCompletion(order);
        }

        Orders saved = ordersRepository.save(order);
        OrderResponse response = DtoMapper.toOrderResponse(saved, false);

        notifyStatusChange(saved, response);
        return response;
    }

    @Override
    @Transactional
    public OrderResponse cancelOrder(Long userId, Role role, Long orderId, CancelOrderRequest request) {
        Orders order = ordersRepository.findDetailedById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        if (role != Role.ADMIN && !order.getCustomer().getId().equals(userId)) {
            throw new ForbiddenException("You can only cancel your own orders");
        }
        if (role != Role.ADMIN && !OrderStateMachine.canCustomerCancel(order.getStatus())) {
            throw new BadRequestException("Order can no longer be cancelled once preparation has started");
        }

        OrderStateMachine.validateTransition(order.getStatus(), OrderStatus.CANCELLED);
        String reason = (request != null && StringUtils.hasText(request.getReason()))
                ? request.getReason().trim()
                : "Cancelled by customer";

        order.setStatus(OrderStatus.CANCELLED);
        order.setCancellationReason(reason);
        restoreInventoryAndHandleRefund(order, reason);

        Orders saved = ordersRepository.save(order);
        OrderResponse response = DtoMapper.toOrderResponse(saved, false);

        notificationService.sendToUser(
                saved.getCustomer(),
                "Order Cancelled",
                "Order " + saved.getOrderNumber() + " has been cancelled.",
                NotificationType.ORDER_CANCELLED,
                saved.getId()
        );
        notificationService.sendToUser(
                saved.getRestaurant().getOwner(),
                "Order Cancelled",
                "Customer cancelled order " + saved.getOrderNumber() + ".",
                NotificationType.ORDER_CANCELLED,
                saved.getId()
        );
        notificationService.publishRestaurantOrder(saved.getRestaurant().getId(), response);
        notificationService.publishOrderUpdate(response);

        return response;
    }

    private void createOrAssignDelivery(Orders order) {
        if (order.getDelivery() != null) {
            return;
        }
        List<DeliveryPartner> availablePartners = deliveryPartnerRepository
                .findByAvailableTrueAndVerifiedTrueOrderByCompletedDeliveriesAsc();
        DeliveryPartner assignedPartner = availablePartners.isEmpty() ? null : availablePartners.get(0);

        BigDecimal earning = order.getDeliveryFee().compareTo(BigDecimal.ZERO) > 0
                ? order.getDeliveryFee()
                : new BigDecimal("35.00");

        Delivery delivery = Delivery.builder()
                .order(order)
                .deliveryPartner(assignedPartner)
                .status(assignedPartner != null ? DeliveryStatus.ASSIGNED : DeliveryStatus.PENDING_ASSIGNMENT)
                .deliveryFeeEarning(earning)
                .assignedAt(assignedPartner != null ? LocalDateTime.now() : null)
                .build();
        order.setDelivery(delivery);
        deliveryRepository.save(delivery);

        if (assignedPartner != null) {
            notificationService.sendToUser(
                    assignedPartner.getUser(),
                    "New Delivery Assigned",
                    "Pickup ready at " + order.getRestaurant().getName() + " for order " + order.getOrderNumber(),
                    NotificationType.DELIVERY_ASSIGNED,
                    delivery.getId()
            );
            notificationService.publishDeliveryUpdate(assignedPartner.getId(), DtoMapper.toDeliveryResponse(delivery));
        }
    }

    private void handleDeliveryCompletion(Orders order) {
        order.setDeliveredAt(LocalDateTime.now());
        if (order.getPaymentMethod() == PaymentMethod.COD && order.getPaymentStatus() == PaymentStatus.PENDING) {
            order.setPaymentStatus(PaymentStatus.COMPLETED);
            if (order.getPayment() != null) {
                order.getPayment().setPaymentStatus(PaymentStatus.COMPLETED);
                order.getPayment().setPaidAt(LocalDateTime.now());
            }
        }
        if (order.getDelivery() != null && order.getDelivery().getStatus() != DeliveryStatus.DELIVERED) {
            Delivery d = order.getDelivery();
            d.setStatus(DeliveryStatus.DELIVERED);
            d.setDeliveredAt(LocalDateTime.now());
            if (d.getDeliveryPartner() != null) {
                DeliveryPartner dp = d.getDeliveryPartner();
                dp.setCompletedDeliveries(dp.getCompletedDeliveries() + 1);
                dp.setTotalEarnings(dp.getTotalEarnings().add(d.getDeliveryFeeEarning()));
                deliveryPartnerRepository.save(dp);
            }
        }
    }

    private void restoreInventoryAndHandleRefund(Orders order, String reason) {
        for (OrderItem item : order.getItems()) {
            FoodItem food = item.getFoodItem();
            food.setStockQuantity(food.getStockQuantity() + item.getQuantity());
            if (food.getStockQuantity() > 0 && food.isActive()) {
                food.setAvailable(true);
            }
            foodItemRepository.save(food);
        }
        if (order.getDelivery() != null) {
            order.getDelivery().setStatus(DeliveryStatus.CANCELLED);
        }
        if (order.getPayment() != null && order.getPayment().getPaymentStatus() == PaymentStatus.COMPLETED) {
            order.setPaymentStatus(PaymentStatus.REFUNDED);
            order.getPayment().setPaymentStatus(PaymentStatus.REFUNDED);
            order.getPayment().setRefundId("rfnd_auto_" + UUID.randomUUID().toString().substring(0, 10));
            order.getPayment().setRefundAmount(order.getPayment().getAmount());
            order.getPayment().setRefundReason(reason);
            order.getPayment().setRefundedAt(LocalDateTime.now());
        }
    }

    private void notifyStatusChange(Orders order, OrderResponse response) {
        NotificationType type = switch (order.getStatus()) {
            case ORDER_CONFIRMED -> NotificationType.ORDER_ACCEPTED;
            case REJECTED -> NotificationType.ORDER_REJECTED;
            case PREPARING -> NotificationType.PREPARING;
            case READY_FOR_PICKUP -> NotificationType.READY_FOR_PICKUP;
            case OUT_FOR_DELIVERY -> NotificationType.DELIVERY_PICKED_UP;
            case DELIVERED -> NotificationType.ORDER_DELIVERED;
            case CANCELLED -> NotificationType.ORDER_CANCELLED;
            default -> NotificationType.GENERAL;
        };

        String message = "Order " + order.getOrderNumber() + " status updated to " + order.getStatus().name().replace('_', ' ') + ".";
        if (order.getStatus() == OrderStatus.REJECTED && StringUtils.hasText(order.getRejectionReason())) {
            message += " Reason: " + order.getRejectionReason();
        }

        notificationService.sendToUser(
                order.getCustomer(),
                "Order Update: " + order.getStatus().name().replace('_', ' '),
                message,
                type,
                order.getId()
        );
        notificationService.publishOrderUpdate(response);
        notificationService.publishRestaurantOrder(order.getRestaurant().getId(), response);
        if (order.getDelivery() != null && order.getDelivery().getDeliveryPartner() != null) {
            notificationService.publishDeliveryUpdate(
                    order.getDelivery().getDeliveryPartner().getId(),
                    DtoMapper.toDeliveryResponse(order.getDelivery())
            );
        }
    }

    private void verifyOrderAccess(Long userId, Role role, Orders order) {
        if (role == Role.ADMIN) {
            return;
        }
        boolean isCustomer = order.getCustomer().getId().equals(userId);
        boolean isOwner = order.getRestaurant().getOwner().getId().equals(userId);
        boolean isPartner = order.getDelivery() != null
                && order.getDelivery().getDeliveryPartner() != null
                && order.getDelivery().getDeliveryPartner().getUser().getId().equals(userId);
        if (!isCustomer && !isOwner && !isPartner) {
            throw new ForbiddenException("You do not have permission to view this order");
        }
    }

    private String formatAddress(Address a) {
        StringBuilder sb = new StringBuilder();
        sb.append(a.getStreetAddress());
        if (StringUtils.hasText(a.getApartment())) {
            sb.append(", ").append(a.getApartment());
        }
        sb.append(", ").append(a.getCity())
                .append(", ").append(a.getState())
                .append(" - ").append(a.getPostalCode());
        if (StringUtils.hasText(a.getLandmark())) {
            sb.append(" (").append(a.getLandmark()).append(")");
        }
        return sb.toString();
    }
}
