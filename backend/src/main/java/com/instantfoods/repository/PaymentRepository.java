package com.instantfoods.repository;

import com.instantfoods.entity.Payment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    @EntityGraph(attributePaths = {"order", "order.customer"})
    Optional<Payment> findWithOrderById(Long id);

    @EntityGraph(attributePaths = {"order", "order.customer"})
    Optional<Payment> findByOrderId(Long orderId);

    Optional<Payment> findByRazorpayOrderId(String razorpayOrderId);

    @EntityGraph(attributePaths = {"order", "order.customer"})
    Page<Payment> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
