package com.instantfoods.service.impl;

import com.instantfoods.dto.CouponRequest;
import com.instantfoods.dto.CouponResponse;
import com.instantfoods.dto.CouponValidateRequest;
import com.instantfoods.dto.CouponValidateResponse;
import com.instantfoods.entity.Coupon;
import com.instantfoods.enums.DiscountType;
import com.instantfoods.exception.BadRequestException;
import com.instantfoods.exception.ConflictException;
import com.instantfoods.exception.ResourceNotFoundException;
import com.instantfoods.repository.CouponRepository;
import com.instantfoods.repository.CouponUsageRepository;
import com.instantfoods.service.CouponService;
import com.instantfoods.util.DtoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CouponServiceImpl implements CouponService {

    private final CouponRepository couponRepository;
    private final CouponUsageRepository couponUsageRepository;

    @Override
    @Transactional(readOnly = true)
    public List<CouponResponse> getAvailableCoupons() {
        LocalDateTime now = LocalDateTime.now();
        return couponRepository
                .findByActiveTrueAndStartDateBeforeAndExpirationDateAfterOrderByExpirationDateAsc(now, now)
                .stream()
                .filter(c -> c.getUsedCount() < c.getUsageLimit())
                .map(DtoMapper::toCouponResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CouponResponse> getAllCoupons() {
        return couponRepository.findAll().stream().map(DtoMapper::toCouponResponse).toList();
    }

    @Override
    @Transactional
    public CouponResponse createCoupon(CouponRequest request) {
        String code = request.getCode().trim().toUpperCase();
        if (couponRepository.existsByCodeIgnoreCase(code)) {
            throw new ConflictException("Coupon code already exists: " + code);
        }
        if (request.getExpirationDate().isBefore(request.getStartDate())) {
            throw new BadRequestException("Expiration date must be after start date");
        }
        Coupon coupon = Coupon.builder()
                .code(code)
                .description(request.getDescription())
                .discountType(request.getDiscountType())
                .discountValue(request.getDiscountValue())
                .minOrderAmount(request.getMinOrderAmount())
                .maxDiscountAmount(request.getMaxDiscountAmount())
                .startDate(request.getStartDate())
                .expirationDate(request.getExpirationDate())
                .usageLimit(request.getUsageLimit())
                .perCustomerLimit(request.getPerCustomerLimit())
                .active(request.isActive())
                .build();
        return DtoMapper.toCouponResponse(couponRepository.save(coupon));
    }

    @Override
    @Transactional
    public CouponResponse updateCoupon(Long id, CouponRequest request) {
        Coupon coupon = couponRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Coupon not found"));
        String code = request.getCode().trim().toUpperCase();
        if (!coupon.getCode().equalsIgnoreCase(code) && couponRepository.existsByCodeIgnoreCase(code)) {
            throw new ConflictException("Coupon code already exists: " + code);
        }
        if (request.getExpirationDate().isBefore(request.getStartDate())) {
            throw new BadRequestException("Expiration date must be after start date");
        }
        coupon.setCode(code);
        coupon.setDescription(request.getDescription());
        coupon.setDiscountType(request.getDiscountType());
        coupon.setDiscountValue(request.getDiscountValue());
        coupon.setMinOrderAmount(request.getMinOrderAmount());
        coupon.setMaxDiscountAmount(request.getMaxDiscountAmount());
        coupon.setStartDate(request.getStartDate());
        coupon.setExpirationDate(request.getExpirationDate());
        coupon.setUsageLimit(request.getUsageLimit());
        coupon.setPerCustomerLimit(request.getPerCustomerLimit());
        coupon.setActive(request.isActive());
        return DtoMapper.toCouponResponse(couponRepository.save(coupon));
    }

    @Override
    @Transactional
    public void deleteCoupon(Long id) {
        Coupon coupon = couponRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Coupon not found"));
        coupon.setActive(false);
        couponRepository.save(coupon);
    }

    @Override
    @Transactional(readOnly = true)
    public CouponValidateResponse validateCoupon(Long userId, CouponValidateRequest request) {
        BigDecimal subtotal = request.getOrderSubtotal() != null ? request.getOrderSubtotal() : BigDecimal.ZERO;
        BigDecimal discount = calculateAndValidateDiscount(request.getCode(), userId, subtotal);
        return CouponValidateResponse.builder()
                .valid(true)
                .code(request.getCode().trim().toUpperCase())
                .message("Coupon applied! You save Rs." + discount)
                .discountAmount(discount)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal calculateAndValidateDiscount(String code, Long userId, BigDecimal subtotal) {
        Coupon coupon = couponRepository.findByCodeIgnoreCase(code.trim())
                .orElseThrow(() -> new BadRequestException("Invalid coupon code: " + code));

        LocalDateTime now = LocalDateTime.now();
        if (!coupon.isActive()) {
            throw new BadRequestException("This coupon is currently inactive");
        }
        if (now.isBefore(coupon.getStartDate()) || now.isAfter(coupon.getExpirationDate())) {
            throw new BadRequestException("This coupon has expired or is not yet active");
        }
        if (coupon.getUsedCount() >= coupon.getUsageLimit()) {
            throw new BadRequestException("This coupon has reached its maximum usage limit");
        }
        long userUsages = couponUsageRepository.countByCouponIdAndUserId(coupon.getId(), userId);
        if (userUsages >= coupon.getPerCustomerLimit()) {
            throw new BadRequestException("You have already reached the usage limit for this coupon");
        }
        if (subtotal.compareTo(coupon.getMinOrderAmount()) < 0) {
            throw new BadRequestException("Minimum order amount of Rs." + coupon.getMinOrderAmount() + " required for this coupon");
        }

        BigDecimal discount;
        if (coupon.getDiscountType() == DiscountType.PERCENTAGE) {
            discount = subtotal.multiply(coupon.getDiscountValue())
                    .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
            if (coupon.getMaxDiscountAmount() != null && discount.compareTo(coupon.getMaxDiscountAmount()) > 0) {
                discount = coupon.getMaxDiscountAmount();
            }
        } else {
            discount = coupon.getDiscountValue();
        }

        if (discount.compareTo(subtotal) > 0) {
            discount = subtotal;
        }
        return discount.setScale(2, RoundingMode.HALF_UP);
    }
}
