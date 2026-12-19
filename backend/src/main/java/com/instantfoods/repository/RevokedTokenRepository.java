package com.instantfoods.repository;

import com.instantfoods.entity.RevokedToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;

import java.time.LocalDateTime;

public interface RevokedTokenRepository extends JpaRepository<RevokedToken, Long> {
    boolean existsByTokenHash(String tokenHash);

    @Modifying
    void deleteByExpiresAtBefore(LocalDateTime now);
}
