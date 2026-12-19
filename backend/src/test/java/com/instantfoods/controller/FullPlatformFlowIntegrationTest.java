package com.instantfoods.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.instantfoods.dto.*;
import com.instantfoods.enums.*;
import com.instantfoods.util.HashUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class FullPlatformFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${app.admin.password}")
    private String adminPassword;

    @Value("${app.razorpay.key-secret}")
    private String razorpaySecret;

    @Test
    void endToEndOrderLifecycleWithAuthCartCouponPaymentDeliveryAndReview() throws Exception {
        // 1. Admin login
        String adminToken = loginAndGetToken(adminEmail, adminPassword);

        // 2. Register Owner, Customer, Delivery Partner
        String ownerToken = registerUser("Chef Owner", "owner.flow@instantfoods.com", "9800000001", Role.RESTAURANT_OWNER);
        String customerToken = registerUser("Test Customer", "cust.flow@instantfoods.com", "9800000002", Role.CUSTOMER);
        String deliveryToken = registerUser("Test Rider", "rider.flow@instantfoods.com", "9800000003", Role.DELIVERY_PARTNER);

        // 3. Admin creates global category and coupon
        FoodCategoryRequest catReq = new FoodCategoryRequest();
        catReq.setName("North Indian");
        catReq.setDescription("Curries & Rice");
        MvcResult catRes = mockMvc.perform(post("/api/categories")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(catReq)))
                .andExpect(status().isCreated())
                .andReturn();
        Long categoryId = extractId(catRes);

        CouponRequest couponReq = new CouponRequest();
        couponReq.setCode("TEST20");
        couponReq.setDescription("20% off");
        couponReq.setDiscountType(DiscountType.PERCENTAGE);
        couponReq.setDiscountValue(new BigDecimal("20.00"));
        couponReq.setMinOrderAmount(new BigDecimal("100.00"));
        couponReq.setMaxDiscountAmount(new BigDecimal("100.00"));
        couponReq.setStartDate(LocalDateTime.now().minusDays(1));
        couponReq.setExpirationDate(LocalDateTime.now().plusDays(10));
        mockMvc.perform(post("/api/coupons")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(couponReq)))
                .andExpect(status().isCreated());

        // 4. Owner creates restaurant -> Admin approves it
        RestaurantRequest restReq = new RestaurantRequest();
        restReq.setName("Royal Tandoor");
        restReq.setCuisineType("Indian");
        restReq.setPhone("0801234567");
        restReq.setAddress("12 MG Road");
        restReq.setCity("Bengaluru");
        restReq.setState("Karnataka");
        restReq.setPostalCode("560001");
        restReq.setOpeningTime(LocalTime.of(9, 0));
        restReq.setClosingTime(LocalTime.of(23, 0));
        restReq.setDeliveryFee(new BigDecimal("30.00"));
        restReq.setMinOrderAmount(new BigDecimal("100.00"));
        MvcResult restRes = mockMvc.perform(post("/api/restaurants")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(restReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.approvalStatus").value("PENDING"))
                .andReturn();
        Long restaurantId = extractId(restRes);

        // Customer cannot approve restaurant
        mockMvc.perform(patch("/api/admin/restaurants/" + restaurantId + "/approval")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"approvalStatus\":\"APPROVED\"}"))
                .andExpect(status().isForbidden());

        // Admin approves restaurant
        mockMvc.perform(patch("/api/admin/restaurants/" + restaurantId + "/approval")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"approvalStatus\":\"APPROVED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.approvalStatus").value("APPROVED"));

        // 5. Owner adds food item
        FoodItemRequest foodReq = new FoodItemRequest();
        foodReq.setRestaurantId(restaurantId);
        foodReq.setCategoryId(categoryId);
        foodReq.setName("Butter Chicken Bowl");
        foodReq.setDescription("Rich creamy butter chicken with rice");
        foodReq.setPrice(new BigDecimal("250.00"));
        foodReq.setVegetarian(false);
        foodReq.setStockQuantity(20);
        MvcResult foodRes = mockMvc.perform(post("/api/foods")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(foodReq)))
                .andExpect(status().isCreated())
                .andReturn();
        Long foodId = extractId(foodRes);

        // 6. Customer adds address, adds item to cart, applies coupon, places Razorpay order
        AddressRequest addrReq = new AddressRequest();
        addrReq.setLabel("Home");
        addrReq.setStreetAddress("100 Indiranagar");
        addrReq.setCity("Bengaluru");
        addrReq.setState("Karnataka");
        addrReq.setPostalCode("560038");
        MvcResult addrRes = mockMvc.perform(post("/api/addresses")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(addrReq)))
                .andExpect(status().isCreated())
                .andReturn();
        Long addressId = extractId(addrRes);

        AddCartItemRequest cartReq = new AddCartItemRequest();
        cartReq.setFoodItemId(foodId);
        cartReq.setQuantity(2);
        mockMvc.perform(post("/api/cart/items")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cartReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.subtotal").value(500.00));

        PlaceOrderRequest orderReq = new PlaceOrderRequest();
        orderReq.setAddressId(addressId);
        orderReq.setPaymentMethod(PaymentMethod.RAZORPAY);
        orderReq.setCouponCode("TEST20");
        MvcResult orderRes = mockMvc.perform(post("/api/orders")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(orderReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.status").value("ORDER_PLACED"))
                .andExpect(jsonPath("$.data.discountAmount").value(100.00))
                .andReturn();
        Long orderId = extractId(orderRes);

        // 7. Create & verify Razorpay payment
        MvcResult payCreateRes = mockMvc.perform(post("/api/payments/create")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"orderId\":" + orderId + "}"))
                .andExpect(status().isOk())
                .andReturn();
        String rzpOrderId = objectMapper.readTree(payCreateRes.getResponse().getContentAsString())
                .path("data").path("razorpayOrderId").asText();
        String rzpPaymentId = "pay_test_777";
        String sig = HashUtil.hmacSha256Hex(rzpOrderId + "|" + rzpPaymentId, razorpaySecret);

        PaymentVerifyRequest verifyReq = new PaymentVerifyRequest();
        verifyReq.setOrderId(orderId);
        verifyReq.setRazorpayOrderId(rzpOrderId);
        verifyReq.setRazorpayPaymentId(rzpPaymentId);
        verifyReq.setRazorpaySignature(sig);
        mockMvc.perform(post("/api/payments/verify")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(verifyReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.paymentStatus").value("COMPLETED"));

        // 8. Owner transitions: ORDER_CONFIRMED -> PREPARING -> READY_FOR_PICKUP
        for (OrderStatus next : new OrderStatus[]{OrderStatus.ORDER_CONFIRMED, OrderStatus.PREPARING, OrderStatus.READY_FOR_PICKUP}) {
            mockMvc.perform(patch("/api/orders/" + orderId + "/status")
                            .header("Authorization", "Bearer " + ownerToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"status\":\"" + next.name() + "\"}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.status").value(next.name()));
        }

        // 9. Delivery Partner accepts and delivers
        MvcResult assignedRes = mockMvc.perform(get("/api/delivery/assigned")
                        .header("Authorization", "Bearer " + deliveryToken))
                .andExpect(status().isOk())
                .andReturn();
        Long deliveryId = objectMapper.readTree(assignedRes.getResponse().getContentAsString())
                .path("data").get(0).path("id").asLong();

        mockMvc.perform(post("/api/delivery/" + deliveryId + "/accept")
                        .header("Authorization", "Bearer " + deliveryToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("ACCEPTED"));

        mockMvc.perform(patch("/api/delivery/" + deliveryId + "/status")
                        .header("Authorization", "Bearer " + deliveryToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"OUT_FOR_DELIVERY\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.orderStatus").value("OUT_FOR_DELIVERY"));

        mockMvc.perform(patch("/api/delivery/" + deliveryId + "/status")
                        .header("Authorization", "Bearer " + deliveryToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"DELIVERED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.orderStatus").value("DELIVERED"));

        // 10. Customer submits review; duplicate review rejected
        ReviewRequest reviewReq = new ReviewRequest();
        reviewReq.setOrderId(orderId);
        reviewReq.setRating(5);
        reviewReq.setComment("Hot and delicious!");
        mockMvc.perform(post("/api/reviews")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reviewReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.rating").value(5));

        mockMvc.perform(post("/api/reviews")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reviewReq)))
                .andExpect(status().isConflict());
    }

    private String loginAndGetToken(String email, String password) throws Exception {
        LoginRequest req = new LoginRequest();
        req.setEmail(email);
        req.setPassword(password);
        MvcResult res = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).path("data").path("accessToken").asText();
    }

    private String registerUser(String name, String email, String phone, Role role) throws Exception {
        RegisterRequest req = new RegisterRequest();
        req.setFullName(name);
        req.setEmail(email);
        req.setPhone(phone);
        req.setPassword("Strong@123");
        req.setConfirmPassword("Strong@123");
        req.setRole(role);
        MvcResult res = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).path("data").path("accessToken").asText();
    }

    private Long extractId(MvcResult result) throws Exception {
        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        return root.path("data").path("id").asLong();
    }
}
