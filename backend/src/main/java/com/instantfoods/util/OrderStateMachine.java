package com.instantfoods.util;

import com.instantfoods.enums.OrderStatus;
import com.instantfoods.exception.BadRequestException;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

public final class OrderStateMachine {

    private static final Map<OrderStatus, Set<OrderStatus>> ALLOWED_TRANSITIONS = new EnumMap<>(OrderStatus.class);

    static {
        ALLOWED_TRANSITIONS.put(OrderStatus.ORDER_PLACED, EnumSet.of(
                OrderStatus.ORDER_CONFIRMED,
                OrderStatus.REJECTED,
                OrderStatus.CANCELLED
        ));
        ALLOWED_TRANSITIONS.put(OrderStatus.ORDER_CONFIRMED, EnumSet.of(
                OrderStatus.PREPARING,
                OrderStatus.CANCELLED
        ));
        ALLOWED_TRANSITIONS.put(OrderStatus.PREPARING, EnumSet.of(
                OrderStatus.READY_FOR_PICKUP,
                OrderStatus.CANCELLED
        ));
        ALLOWED_TRANSITIONS.put(OrderStatus.READY_FOR_PICKUP, EnumSet.of(
                OrderStatus.OUT_FOR_DELIVERY
        ));
        ALLOWED_TRANSITIONS.put(OrderStatus.OUT_FOR_DELIVERY, EnumSet.of(
                OrderStatus.DELIVERED
        ));
        ALLOWED_TRANSITIONS.put(OrderStatus.DELIVERED, EnumSet.noneOf(OrderStatus.class));
        ALLOWED_TRANSITIONS.put(OrderStatus.CANCELLED, EnumSet.noneOf(OrderStatus.class));
        ALLOWED_TRANSITIONS.put(OrderStatus.REJECTED, EnumSet.noneOf(OrderStatus.class));
    }

    private OrderStateMachine() {}

    public static void validateTransition(OrderStatus current, OrderStatus target) {
        if (current == target) {
            throw new BadRequestException("Order is already in status " + current);
        }
        Set<OrderStatus> allowed = ALLOWED_TRANSITIONS.getOrDefault(current, EnumSet.noneOf(OrderStatus.class));
        if (!allowed.contains(target)) {
            throw new BadRequestException("Invalid order status transition from " + current + " to " + target);
        }
    }

    public static boolean canCustomerCancel(OrderStatus current) {
        return current == OrderStatus.ORDER_PLACED || current == OrderStatus.ORDER_CONFIRMED;
    }
}
