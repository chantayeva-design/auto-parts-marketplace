package com.example.autopartsmarketplace.promotion.repository;

import com.example.autopartsmarketplace.promotion.entity.PromotionUsageEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PromotionUsageRepository
        extends JpaRepository<PromotionUsageEntity, Long> {

    boolean existsByPromotionIdAndUserId(
            Long promotionId,
            Long userId
    );
}
