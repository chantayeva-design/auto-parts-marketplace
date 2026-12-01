package com.example.autopartsmarketplace.promotion.service.impl;


import com.example.autopartsmarketplace.enums.PromotionType;
import com.example.autopartsmarketplace.exception.BusinessException;
import com.example.autopartsmarketplace.order.entity.CustomerOrderEntity;
import com.example.autopartsmarketplace.promotion.dto.CreatePromotionRequestDto;
import com.example.autopartsmarketplace.promotion.dto.PromotionResponseDto;
import com.example.autopartsmarketplace.promotion.entity.PromotionEntity;
import com.example.autopartsmarketplace.promotion.entity.PromotionUsageEntity;
import com.example.autopartsmarketplace.promotion.mapper.PromotionMapper;
import com.example.autopartsmarketplace.promotion.repository.PromotionRepository;
import com.example.autopartsmarketplace.promotion.repository.PromotionUsageRepository;
import com.example.autopartsmarketplace.promotion.service.PromotionService;
import com.example.autopartsmarketplace.promotion.service.model.PromotionApplication;
import com.example.autopartsmarketplace.user.entity.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
@Slf4j
@Service
@RequiredArgsConstructor
public class PromotionServiceImpl implements PromotionService {

    private final PromotionRepository promotionRepository;
    private final PromotionUsageRepository promotionUsageRepository;
    private final PromotionMapper promotionMapper;

    @Override
    @Transactional
    public PromotionResponseDto createPromotion(
            CreatePromotionRequestDto requestDto
    ) {
        String code = requestDto.getCode()
                .trim()
                .toUpperCase();

        if (promotionRepository.existsByCodeIgnoreCase(code)) {
            throw new BusinessException(
                    "Bu promo kod artıq mövcuddur"
            );
        }

        validatePromotion(requestDto);

        PromotionEntity promotionEntity = new PromotionEntity();
        promotionEntity.setCode(code);
        promotionEntity.setPromotionType(
                requestDto.getPromotionType()
        );
        promotionEntity.setDiscountValue(
                requestDto.getDiscountValue()
        );
        promotionEntity.setMinimumOrderAmount(
                requestDto.getMinimumOrderAmount()
        );
        promotionEntity.setStartsAt(requestDto.getStartsAt());
        promotionEntity.setEndsAt(requestDto.getEndsAt());
        promotionEntity.setUsageLimit(
                requestDto.getUsageLimit()
        );
        promotionEntity.setUsageCount(0);
        promotionEntity.setActive(true);
        PromotionEntity savedPromotion =
                promotionRepository.save(promotionEntity);

        log.info(
                "Promotion created: promotionId={}, code={}",
                savedPromotion.getId(),
                savedPromotion.getCode()
        );

        return promotionMapper.toResponseDto(savedPromotion);

    }

    @Override
    @Transactional
    public PromotionApplication applyPromotion(
            String promoCode,
            UserEntity userEntity,
            BigDecimal subtotalPrice
    ) {
        PromotionEntity promotionEntity = promotionRepository
                .findByCodeForUpdate(promoCode.trim())
                .orElseThrow(() -> new BusinessException(
                        "Promo kod tapılmadı"
                ));

        validatePromotionForCheckout(
                promotionEntity,
                userEntity,
                subtotalPrice
        );

        BigDecimal discountAmount = calculateDiscount(
                promotionEntity,
                subtotalPrice
        );

        log.info(
                "Promotion applied: userId={}, code={}, discountAmount={}",
                userEntity.getId(),
                promotionEntity.getCode(),
                discountAmount
        );

        return new PromotionApplication(
                promotionEntity,
                discountAmount
        );
    }

    @Override
    @Transactional
    public void registerUsage(
            PromotionApplication promotionApplication,
            UserEntity userEntity,
            CustomerOrderEntity orderEntity
    ) {
        PromotionEntity promotionEntity =
                promotionApplication.getPromotionEntity();

        promotionEntity.setUsageCount(
                promotionEntity.getUsageCount() + 1
        );

        promotionRepository.save(promotionEntity);

        PromotionUsageEntity usageEntity =
                new PromotionUsageEntity();

        usageEntity.setPromotion(promotionEntity);
        usageEntity.setUser(userEntity);
        usageEntity.setOrder(orderEntity);

        promotionUsageRepository.save(usageEntity);
    }

    private void validatePromotion(
            CreatePromotionRequestDto requestDto
    ) {
        if (!requestDto.getStartsAt()
                .isBefore(requestDto.getEndsAt())) {
            throw new BusinessException(
                    "Başlanğıc tarixi bitmə tarixindən əvvəl olmalıdır"
            );
        }

        boolean invalidPercentage =
                requestDto.getPromotionType()
                        == PromotionType.PERCENTAGE
                        && requestDto.getDiscountValue()
                        .compareTo(BigDecimal.valueOf(100)) > 0;

        if (invalidPercentage) {
            throw new BusinessException(
                    "Faiz endirimi 100-dən çox ola bilməz"
            );
        }
    }

    private void validatePromotionForCheckout(
            PromotionEntity promotionEntity,
            UserEntity userEntity,
            BigDecimal subtotalPrice
    ) {
        LocalDateTime now = LocalDateTime.now();

        if (!promotionEntity.getActive()) {
            throw new BusinessException(
                    "Promo kod aktiv deyil"
            );
        }

        if (now.isBefore(promotionEntity.getStartsAt())
                || now.isAfter(promotionEntity.getEndsAt())) {
            throw new BusinessException(
                    "Promo kodun istifadə müddəti bitib"
            );
        }

        if (subtotalPrice.compareTo(
                promotionEntity.getMinimumOrderAmount()
        ) < 0) {
            throw new BusinessException(
                    "Sifariş məbləği promo kod üçün kifayət deyil"
            );
        }

        Integer usageLimit = promotionEntity.getUsageLimit();

        if (usageLimit != null
                && promotionEntity.getUsageCount() >= usageLimit) {
            throw new BusinessException(
                    "Promo kodun istifadə limiti bitib"
            );
        }

        boolean alreadyUsed = promotionUsageRepository
                .existsByPromotionIdAndUserId(
                        promotionEntity.getId(),
                        userEntity.getId()
                );

        if (alreadyUsed) {
            throw new BusinessException(
                    "Bu promo koddan artıq istifadə etmisiniz"
            );
        }
    }

    private BigDecimal calculateDiscount(
            PromotionEntity promotionEntity,
            BigDecimal subtotalPrice
    ) {
        BigDecimal discountAmount;

        if (promotionEntity.getPromotionType()
                == PromotionType.PERCENTAGE) {
            discountAmount = subtotalPrice
                    .multiply(promotionEntity.getDiscountValue())
                    .divide(
                            BigDecimal.valueOf(100),
                            2,
                            RoundingMode.HALF_UP
                    );
        } else {
            discountAmount = promotionEntity.getDiscountValue();
        }

        return discountAmount.min(subtotalPrice);
    }
}