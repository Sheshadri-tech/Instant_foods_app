package com.instantfoods.util;

import com.instantfoods.enums.OrderStatus;
import com.instantfoods.exception.BadRequestException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OrderStateMachineTest {

    @Test
    void validForwardTransitionsShouldSucceed() {
        assertDoesNotThrow(() -> OrderStateMachine.validateTransition(OrderStatus.ORDER_PLACED, OrderStatus.ORDER_CONFIRMED));
        assertDoesNotThrow(() -> OrderStateMachine.validateTransition(OrderStatus.ORDER_CONFIRMED, OrderStatus.PREPARING));
        assertDoesNotThrow(() -> OrderStateMachine.validateTransition(OrderStatus.PREPARING, OrderStatus.READY_FOR_PICKUP));
        assertDoesNotThrow(() -> OrderStateMachine.validateTransition(OrderStatus.READY_FOR_PICKUP, OrderStatus.OUT_FOR_DELIVERY));
        assertDoesNotThrow(() -> OrderStateMachine.validateTransition(OrderStatus.OUT_FOR_DELIVERY, OrderStatus.DELIVERED));
    }

    @Test
    void invalidBackwardOrSkippedTransitionsShouldThrow() {
        assertThrows(BadRequestException.class,
                () -> OrderStateMachine.validateTransition(OrderStatus.ORDER_PLACED, OrderStatus.DELIVERED));
        assertThrows(BadRequestException.class,
                () -> OrderStateMachine.validateTransition(OrderStatus.DELIVERED, OrderStatus.CANCELLED));
        assertThrows(BadRequestException.class,
                () -> OrderStateMachine.validateTransition(OrderStatus.CANCELLED, OrderStatus.ORDER_CONFIRMED));
        assertThrows(BadRequestException.class,
                () -> OrderStateMachine.validateTransition(OrderStatus.PREPARING, OrderStatus.PREPARING));
    }
}
