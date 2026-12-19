package com.instantfoods.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.instantfoods.dto.*;
import com.instantfoods.entity.Orders;
import com.instantfoods.entity.Payment;
import com.instantfoods.enums.NotificationType;
import com.instantfoods.enums.PaymentMethod;
import com.instantfoods.enums.PaymentStatus;
import com.instantfoods.exception.BadRequestException;
import com.instantfoods.exception.ForbiddenException;
import com.instantfoods.exception.ResourceNotFoundException;
import com.instantfoods.repository.OrdersRepository;
import com.instantfoods.repository.PaymentRepository;
import com.instantfoods.service.NotificationService;
import com.instantfoods.service.PaymentService;
import com.instantfoods.util.DtoMapper;
import com.instantfoods.util.HashUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrdersRepository ordersRepository;
    private final NotificationService notificationService;
    private final ObjectMapper objectMapper;

    @Value("${app.razorpay.key-id:}")
    private String razorpayKeyId;

    @Value("${app.razorpay.key-secret:}")
    private String razorpayKeySecret;

    @Value("${app.razorpay.currency:INR}")
    private String currency;

    @Override
    @Transactional
    public PaymentCreateResponse createPaymentOrder(Long customerId, PaymentCreateRequest request) {
        Orders order = ordersRepository.findDetailedById(request.getOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        if (!order.getCustomer().getId().equals(customerId)) {
            throw new ForbiddenException("You can only initiate payment for your own order");
        }
        if (order.getPaymentMethod() != PaymentMethod.RAZORPAY) {
            throw new BadRequestException("Order payment method is not Razorpay");
        }

        Payment payment = paymentRepository.findByOrderId(order.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Payment record not found"));

        if (payment.getPaymentStatus() == PaymentStatus.COMPLETED) {
            throw new BadRequestException("Payment is already completed for this order");
        }

        long amountInPaise = order.getTotalAmount().multiply(new BigDecimal("100")).longValueExact();
        boolean isLiveConfigured = isLiveRazorpayConfigured();
        String rzpOrderId = payment.getRazorpayOrderId();

        if (!StringUtils.hasText(rzpOrderId)) {
            if (isLiveConfigured) {
                rzpOrderId = createRemoteRazorpayOrder(amountInPaise, order.getOrderNumber());
            } else {
                rzpOrderId = "order_test_" + UUID.randomUUID().toString().replace("-", "").substring(0, 14);
            }
            payment.setRazorpayOrderId(rzpOrderId);
            paymentRepository.save(payment);
        }

        return PaymentCreateResponse.builder()
                .paymentId(payment.getId())
                .orderId(order.getId())
                .orderNumber(order.getOrderNumber())
                .razorpayOrderId(rzpOrderId)
                .razorpayKeyId(StringUtils.hasText(razorpayKeyId) ? razorpayKeyId : "rzp_test_local_key")
                .amount(order.getTotalAmount())
                .amountInPaise(amountInPaise)
                .currency(currency)
                .testMode(!isLiveConfigured || razorpayKeyId.startsWith("rzp_test_"))
                .build();
    }

    @Override
    @Transactional
    public PaymentResponse verifyPayment(Long customerId, PaymentVerifyRequest request) {
        Orders order = ordersRepository.findDetailedById(request.getOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        if (!order.getCustomer().getId().equals(customerId)) {
            throw new ForbiddenException("Unauthorized payment verification attempt");
        }

        Payment payment = paymentRepository.findByOrderId(order.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Payment record not found"));

        // Idempotent duplicate callback handling
        if (payment.getPaymentStatus() == PaymentStatus.COMPLETED) {
            if (request.getRazorpayPaymentId().equals(payment.getRazorpayPaymentId())) {
                return DtoMapper.toPaymentResponse(payment);
            }
            throw new BadRequestException("Order has already been paid");
        }

        if (!StringUtils.hasText(payment.getRazorpayOrderId()) ||
                !payment.getRazorpayOrderId().equals(request.getRazorpayOrderId())) {
            throw new BadRequestException("Razorpay order ID mismatch");
        }

        String secret = StringUtils.hasText(razorpayKeySecret) ? razorpayKeySecret : "rzp_test_local_secret_123456";
        String payload = request.getRazorpayOrderId() + "|" + request.getRazorpayPaymentId();
        String expectedSignature = HashUtil.hmacSha256Hex(payload, secret);

        boolean validSignature = MessageDigest.isEqual(
                expectedSignature.getBytes(StandardCharsets.UTF_8),
                request.getRazorpaySignature().trim().toLowerCase().getBytes(StandardCharsets.UTF_8)
        );

        if (!validSignature) {
            payment.setPaymentStatus(PaymentStatus.FAILED);
            payment.setFailureReason("Invalid payment signature verification");
            paymentRepository.save(payment);
            order.setPaymentStatus(PaymentStatus.FAILED);
            ordersRepository.save(order);

            notificationService.sendToUser(
                    order.getCustomer(),
                    "Payment Verification Failed",
                    "Signature verification failed for order " + order.getOrderNumber() + ".",
                    NotificationType.PAYMENT_FAILED,
                    order.getId()
            );
            throw new BadRequestException("Payment signature verification failed");
        }

        payment.setPaymentStatus(PaymentStatus.COMPLETED);
        payment.setRazorpayPaymentId(request.getRazorpayPaymentId().trim());
        payment.setRazorpaySignature(request.getRazorpaySignature().trim());
        payment.setFailureReason(null);
        payment.setPaidAt(LocalDateTime.now());
        paymentRepository.save(payment);

        order.setPaymentStatus(PaymentStatus.COMPLETED);
        ordersRepository.save(order);

        notificationService.sendToUser(
                order.getCustomer(),
                "Payment Successful",
                "Payment of Rs." + order.getTotalAmount() + " completed for order " + order.getOrderNumber() + ".",
                NotificationType.PAYMENT_COMPLETED,
                order.getId()
        );
        notificationService.publishOrderUpdate(DtoMapper.toOrderResponse(order, false));

        return DtoMapper.toPaymentResponse(payment);
    }

    @Override
    @Transactional
    public PaymentResponse recordPaymentFailure(Long customerId, PaymentFailureRequest request) {
        Orders order = ordersRepository.findDetailedById(request.getOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        if (!order.getCustomer().getId().equals(customerId)) {
            throw new ForbiddenException("Unauthorized operation");
        }

        Payment payment = paymentRepository.findByOrderId(order.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Payment record not found"));

        if (payment.getPaymentStatus() == PaymentStatus.COMPLETED) {
            throw new BadRequestException("Cannot mark a completed payment as failed");
        }

        payment.setPaymentStatus(PaymentStatus.FAILED);
        payment.setFailureReason(StringUtils.hasText(request.getReason()) ? request.getReason() : "Payment cancelled or failed");
        paymentRepository.save(payment);

        order.setPaymentStatus(PaymentStatus.FAILED);
        ordersRepository.save(order);

        notificationService.sendToUser(
                order.getCustomer(),
                "Payment Failed",
                "Payment failed for order " + order.getOrderNumber() + ". You may retry payment.",
                NotificationType.PAYMENT_FAILED,
                order.getId()
        );

        return DtoMapper.toPaymentResponse(payment);
    }

    @Override
    @Transactional
    public PaymentResponse refundPayment(Long paymentId, RefundRequest request) {
        Payment payment = paymentRepository.findWithOrderById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));

        if (payment.getPaymentStatus() != PaymentStatus.COMPLETED) {
            throw new BadRequestException("Only completed payments can be refunded");
        }

        BigDecimal refundAmount = request.getAmount() != null ? request.getAmount() : payment.getAmount();
        if (refundAmount.compareTo(payment.getAmount()) > 0) {
            throw new BadRequestException("Refund amount cannot exceed paid amount");
        }

        payment.setPaymentStatus(PaymentStatus.REFUNDED);
        payment.setRefundId("rfnd_" + UUID.randomUUID().toString().replace("-", "").substring(0, 14));
        payment.setRefundAmount(refundAmount);
        payment.setRefundReason(request.getReason().trim());
        payment.setRefundedAt(LocalDateTime.now());
        paymentRepository.save(payment);

        Orders order = payment.getOrder();
        order.setPaymentStatus(PaymentStatus.REFUNDED);
        ordersRepository.save(order);

        notificationService.sendToUser(
                order.getCustomer(),
                "Refund Processed",
                "Refund of Rs." + refundAmount + " processed for order " + order.getOrderNumber() + ".",
                NotificationType.GENERAL,
                order.getId()
        );

        return DtoMapper.toPaymentResponse(payment);
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentResponse getPaymentById(Long userId, boolean isAdmin, Long paymentId) {
        Payment payment = paymentRepository.findWithOrderById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));
        if (!isAdmin && !payment.getOrder().getCustomer().getId().equals(userId)) {
            throw new ForbiddenException("Access denied");
        }
        return DtoMapper.toPaymentResponse(payment);
    }

    private boolean isLiveRazorpayConfigured() {
        return StringUtils.hasText(razorpayKeyId)
                && StringUtils.hasText(razorpayKeySecret)
                && !razorpayKeyId.equals("rzp_test_local_key");
    }

    private String createRemoteRazorpayOrder(long amountInPaise, String receipt) {
        try {
            String auth = Base64.getEncoder().encodeToString(
                    (razorpayKeyId + ":" + razorpayKeySecret).getBytes(StandardCharsets.UTF_8));
            String body = objectMapper.writeValueAsString(Map.of(
                    "amount", amountInPaise,
                    "currency", currency,
                    "receipt", receipt
            ));
            HttpRequest httpRequest = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.razorpay.com/v1/orders"))
                    .header("Authorization", "Basic " + auth)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            HttpResponse<String> response = HttpClient.newHttpClient()
                    .send(httpRequest, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                JsonNode json = objectMapper.readTree(response.body());
                return json.get("id").asText();
            }
            throw new BadRequestException("Razorpay order creation failed with status " + response.statusCode());
        } catch (BadRequestException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("Error calling Razorpay Orders API", ex);
            throw new BadRequestException("Unable to reach Razorpay gateway: " + ex.getMessage());
        }
    }
}
