package com.instantfoods.repository;

import com.instantfoods.entity.DeliveryPartner;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DeliveryPartnerRepository extends JpaRepository<DeliveryPartner, Long> {
    @EntityGraph(attributePaths = {"user"})
    Optional<DeliveryPartner> findByUserId(Long userId);

    @EntityGraph(attributePaths = {"user"})
    List<DeliveryPartner> findByAvailableTrueAndVerifiedTrueOrderByCompletedDeliveriesAsc();

    @EntityGraph(attributePaths = {"user"})
    Page<DeliveryPartner> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
