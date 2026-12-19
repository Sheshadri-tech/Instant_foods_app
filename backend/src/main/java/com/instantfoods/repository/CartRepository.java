package com.instantfoods.repository;

import com.instantfoods.entity.Cart;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, Long> {
    @EntityGraph(attributePaths = {"restaurant", "items", "items.foodItem"})
    Optional<Cart> findByUserId(Long userId);
}
