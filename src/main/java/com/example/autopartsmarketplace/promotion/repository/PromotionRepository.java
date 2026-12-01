package com.example.autopartsmarketplace.promotion.repository;

import com.example.autopartsmarketplace.promotion.entity.PromotionEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PromotionRepository
        extends JpaRepository<PromotionEntity, Long> {

    boolean existsByCodeIgnoreCase(String code);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select promotion
            from PromotionEntity promotion
            where upper(promotion.code) = upper(:code)
              and promotion.deleted = false
            """)
    Optional<PromotionEntity> findByCodeForUpdate(
            @Param("code") String code
    );
}