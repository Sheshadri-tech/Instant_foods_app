package com.instantfoods.repository;

import com.instantfoods.entity.Delivery;
import com.instantfoods.enums.DeliveryStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DeliveryRepository extends JpaRepository<Delivery, Long> {
    @EntityGraph(attributePaths = {"order", "order.restaurant", "order.customer", "deliveryPartner", "deliveryPartner.user"})
    Optional<Delivery> findDetailedById(Long id);

    @EntityGraph(attributePaths = {"order", "order.restaurant", "order.customer", "deliveryPartner", "deliveryPartner.user"})
    Optional<Delivery> findByOrderId(Long orderId);

    @EntityGraph(attributePaths = {"order", "order.restaurant", "order.customer", "deliveryPartner", "deliveryPartner.user"})
    List<Delivery> findByDeliveryPartnerIdAndStatusInOrderByCreatedAtDesc(Long partnerId, List<DeliveryStatus> statuses);

    @EntityGraph(attributePaths = {"order", "order.restaurant", "order.customer", "deliveryPartner", "deliveryPartner.user"})
    Page<Delivery> findByDeliveryPartnerIdAndStatusOrderByDeliveredAtDesc(Long partnerId, DeliveryStatus status, Pageable pageable);
}
