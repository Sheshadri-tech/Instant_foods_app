package com.instantfoods.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.instantfoods.dto.PaymentResponse;
import com.instantfoods.dto.PaymentVerifyRequest;
import com.instantfoods.entity.Orders;
import com.instantfoods.entity.Payment;
import com.instantfoods.entity.User;
import com.instantfoods.enums.PaymentMethod;
import com.instantfoods.enums.PaymentStatus;
import com.instantfoods.exception.BadRequestException;
import com.instantfoods.repository.OrdersRepository;
import com.instantfoods.repository.PaymentRepository;
import com.instantfoods.service.impl.PaymentServiceImpl;
import com.instantfoods.util.HashUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentServiceImplTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private OrdersRepository ordersRepository;

    @Mock
    private NotificationService notificationService;

    private PaymentServiceImpl paymentService;

    @BeforeEach
    void setUp() {
        paymentService = new PaymentServiceImpl(paymentRepository, ordersRepository, notificationService, new ObjectMapper());
        ReflectionTestUtils.setField(paymentService, "razorpayKeyId", "rzp_test_local_key");
        ReflectionTestUtils.setField(paymentService, "razorpayKeySecret", "test_secret_123");
        ReflectionTestUtils.setField(paymentService, "currency", "INR");
    }

    @Test
    void verifyPaymentShouldSucceedWithValidHmacSignature() {
        User customer = User.builder().id(1L).fullName("Test User").build();
        Orders order = Orders.builder().id(100L).orderNumber("IF-2026-100").customer(customer)
                .totalAmount(new BigDecimal("350.00")).paymentMethod(PaymentMethod.RAZORPAY).build();
        Payment payment = Payment.builder().id(10L).order(order).paymentMethod(PaymentMethod.RAZORPAY)
                .paymentStatus(PaymentStatus.PENDING).amount(new BigDecimal("350.00")).currency("INR")
                .razorpayOrderId("order_test_123").build();

        when(ordersRepository.findDetailedById(100L)).thenReturn(Optional.of(order));
        when(paymentRepository.findByOrderId(100L)).thenReturn(Optional.of(payment));
        when(paymentRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(ordersRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        String validSig = HashUtil.hmacSha256Hex("order_test_123|pay_test_999", "test_secret_123");
        PaymentVerifyRequest req = new PaymentVerifyRequest();
        req.setOrderId(100L);
        req.setRazorpayOrderId("order_test_123");
        req.setRazorpayPaymentId("pay_test_999");
        req.setRazorpaySignature(validSig);

        PaymentResponse resp = paymentService.verifyPayment(1L, req);
        assertEquals(PaymentStatus.COMPLETED, resp.getPaymentStatus());
        assertEquals("pay_test_999", resp.getRazorpayPaymentId());
    }

    @Test
    void verifyPaymentShouldRejectInvalidSignature() {
        User customer = User.builder().id(1L).fullName("Test User").build();
        Orders order = Orders.builder().id(100L).orderNumber("IF-2026-100").customer(customer)
                .totalAmount(new BigDecimal("350.00")).paymentMethod(PaymentMethod.RAZORPAY).build();
        Payment payment = Payment.builder().id(10L).order(order).paymentMethod(PaymentMethod.RAZORPAY)
                .paymentStatus(PaymentStatus.PENDING).amount(new BigDecimal("350.00")).currency("INR")
                .razorpayOrderId("order_test_123").build();

        when(ordersRepository.findDetailedById(100L)).thenReturn(Optional.of(order));
        when(paymentRepository.findByOrderId(100L)).thenReturn(Optional.of(payment));

        PaymentVerifyRequest req = new PaymentVerifyRequest();
        req.setOrderId(100L);
        req.setRazorpayOrderId("order_test_123");
        req.setRazorpayPaymentId("pay_test_999");
        req.setRazorpaySignature("tampered_signature");

        assertThrows(BadRequestException.class, () -> paymentService.verifyPayment(1L, req));
        assertEquals(PaymentStatus.FAILED, payment.getPaymentStatus());
    }
}
