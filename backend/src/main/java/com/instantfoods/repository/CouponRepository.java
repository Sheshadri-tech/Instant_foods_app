package com.instantfoods.repository;

import com.instantfoods.entity.Coupon;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface CouponRepository extends JpaRepository<Coupon, Long> {
    Optional<Coupon> findByCodeIgnoreCase(String code);
    boolean existsByCodeIgnoreCase(String code);
    List<Coupon> findByActiveTrueAndStartDateBeforeAndExpirationDateAfterOrderByExpirationDateAsc(LocalDateTime now1, LocalDateTime now2);
}
