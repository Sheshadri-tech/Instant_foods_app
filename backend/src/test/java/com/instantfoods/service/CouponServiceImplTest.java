package com.instantfoods.service;

import com.instantfoods.entity.Coupon;
import com.instantfoods.enums.DiscountType;
import com.instantfoods.exception.BadRequestException;
import com.instantfoods.repository.CouponRepository;
import com.instantfoods.repository.CouponUsageRepository;
import com.instantfoods.service.impl.CouponServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CouponServiceImplTest {

    @Mock
    private CouponRepository couponRepository;

    @Mock
    private CouponUsageRepository couponUsageRepository;

    @InjectMocks
    private CouponServiceImpl couponService;

    @Test
    void percentageCouponShouldRespectMaxDiscountCap() {
        Coupon coupon = Coupon.builder()
                .id(1L)
                .code("WELCOME20")
                .discountType(DiscountType.PERCENTAGE)
                .discountValue(new BigDecimal("20.00"))
                .minOrderAmount(new BigDecimal("200.00"))
                .maxDiscountAmount(new BigDecimal("100.00"))
                .startDate(LocalDateTime.now().minusDays(1))
                .expirationDate(LocalDateTime.now().plusDays(10))
                .usageLimit(100)
                .usedCount(0)
                .perCustomerLimit(1)
                .active(true)
                .build();

        when(couponRepository.findByCodeIgnoreCase("WELCOME20")).thenReturn(Optional.of(coupon));
        when(couponUsageRepository.countByCouponIdAndUserId(1L, 10L)).thenReturn(0L);

        BigDecimal discount = couponService.calculateAndValidateDiscount("WELCOME20", 10L, new BigDecimal("800.00"));
        assertEquals(new BigDecimal("100.00"), discount);
    }

    @Test
    void couponShouldFailWhenSubtotalBelowMinimum() {
        Coupon coupon = Coupon.builder()
                .id(2L)
                .code("FLAT50")
                .discountType(DiscountType.FIXED)
                .discountValue(new BigDecimal("50.00"))
                .minOrderAmount(new BigDecimal("300.00"))
                .startDate(LocalDateTime.now().minusDays(1))
                .expirationDate(LocalDateTime.now().plusDays(10))
                .usageLimit(100)
                .usedCount(0)
                .perCustomerLimit(1)
                .active(true)
                .build();

        when(couponRepository.findByCodeIgnoreCase("FLAT50")).thenReturn(Optional.of(coupon));
        when(couponUsageRepository.countByCouponIdAndUserId(2L, 10L)).thenReturn(0L);

        assertThrows(BadRequestException.class,
                () -> couponService.calculateAndValidateDiscount("FLAT50", 10L, new BigDecimal("150.00")));
    }

    @Test
    void couponShouldFailWhenCustomerExceedsUsageLimit() {
        Coupon coupon = Coupon.builder()
                .id(3L)
                .code("ONCE")
                .discountType(DiscountType.FIXED)
                .discountValue(new BigDecimal("50.00"))
                .minOrderAmount(BigDecimal.ZERO)
                .startDate(LocalDateTime.now().minusDays(1))
                .expirationDate(LocalDateTime.now().plusDays(10))
                .usageLimit(100)
                .usedCount(5)
                .perCustomerLimit(1)
                .active(true)
                .build();

        when(couponRepository.findByCodeIgnoreCase("ONCE")).thenReturn(Optional.of(coupon));
        when(couponUsageRepository.countByCouponIdAndUserId(3L, 10L)).thenReturn(1L);

        assertThrows(BadRequestException.class,
                () -> couponService.calculateAndValidateDiscount("ONCE", 10L, new BigDecimal("500.00")));
    }
}
