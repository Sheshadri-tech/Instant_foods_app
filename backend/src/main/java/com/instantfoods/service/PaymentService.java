package com.instantfoods.service;

import com.instantfoods.dto.*;

public interface PaymentService {
    PaymentCreateResponse createPaymentOrder(Long customerId, PaymentCreateRequest request);
    PaymentResponse verifyPayment(Long customerId, PaymentVerifyRequest request);
    PaymentResponse recordPaymentFailure(Long customerId, PaymentFailureRequest request);
    PaymentResponse refundPayment(Long paymentId, RefundRequest request);
    PaymentResponse getPaymentById(Long userId, boolean isAdmin, Long paymentId);
}
