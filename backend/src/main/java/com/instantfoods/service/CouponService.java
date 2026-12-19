package com.instantfoods.service;

import com.instantfoods.dto.CouponRequest;
import com.instantfoods.dto.CouponResponse;
import com.instantfoods.dto.CouponValidateRequest;
import com.instantfoods.dto.CouponValidateResponse;

import java.math.BigDecimal;
import java.util.List;

public interface CouponService {
    List<CouponResponse> getAvailableCoupons();
    List<CouponResponse> getAllCoupons();
    CouponResponse createCoupon(CouponRequest request);
    CouponResponse updateCoupon(Long id, CouponRequest request);
    void deleteCoupon(Long id);
    CouponValidateResponse validateCoupon(Long userId, CouponValidateRequest request);
    BigDecimal calculateAndValidateDiscount(String code, Long userId, BigDecimal subtotal);
}
