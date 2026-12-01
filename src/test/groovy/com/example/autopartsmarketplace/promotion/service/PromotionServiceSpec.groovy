package com.example.autopartsmarketplace.promotion.service

import com.example.autopartsmarketplace.enums.PromotionType
import com.example.autopartsmarketplace.exception.BusinessException
import com.example.autopartsmarketplace.promotion.entity.PromotionEntity
import com.example.autopartsmarketplace.promotion.mapper.PromotionMapper
import com.example.autopartsmarketplace.promotion.repository.PromotionRepository
import com.example.autopartsmarketplace.promotion.repository.PromotionUsageRepository
import com.example.autopartsmarketplace.promotion.service.impl.PromotionServiceImpl
import com.example.autopartsmarketplace.user.entity.UserEntity
import spock.lang.Specification

import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.Optional

class PromotionServiceSpec extends Specification {

    PromotionRepository promotionRepository = Mock()
    PromotionUsageRepository promotionUsageRepository = Mock()
    PromotionMapper promotionMapper = Mock()

    PromotionService promotionService = new PromotionServiceImpl(
            promotionRepository,
            promotionUsageRepository,
            promotionMapper
    )

    def "should calculate percentage discount for valid promo code"() {
        given:
        def user = new UserEntity()
        user.setId(1L)

        def promotion = new PromotionEntity()
        promotion.setId(1L)
        promotion.setCode("SAVE10")
        promotion.setPromotionType(PromotionType.PERCENTAGE)
        promotion.setDiscountValue(new BigDecimal("10.00"))
        promotion.setMinimumOrderAmount(new BigDecimal("50.00"))
        promotion.setStartsAt(LocalDateTime.now().minusDays(1))
        promotion.setEndsAt(LocalDateTime.now().plusDays(1))
        promotion.setUsageCount(0)
        promotion.setActive(true)

        promotionRepository.findByCodeForUpdate("SAVE10") >>
                Optional.of(promotion)

        promotionUsageRepository.existsByPromotionIdAndUserId(
                1L,
                1L
        ) >> false

        when:
        def result = promotionService.applyPromotion(
                "SAVE10",
                user,
                new BigDecimal("200.00")
        )

        then:
        result.promotionEntity == promotion
        result.discountAmount == new BigDecimal("20.00")
    }

    def "should throw exception when promo code is expired"() {
        given:
        def user = new UserEntity()
        user.setId(1L)

        def promotion = new PromotionEntity()
        promotion.setId(1L)
        promotion.setCode("OLD10")
        promotion.setPromotionType(PromotionType.PERCENTAGE)
        promotion.setDiscountValue(new BigDecimal("10.00"))
        promotion.setMinimumOrderAmount(BigDecimal.ZERO)
        promotion.setStartsAt(LocalDateTime.now().minusDays(10))
        promotion.setEndsAt(LocalDateTime.now().minusDays(1))
        promotion.setUsageCount(0)
        promotion.setActive(true)

        promotionRepository.findByCodeForUpdate("OLD10") >>
                Optional.of(promotion)

        when:
        promotionService.applyPromotion(
                "OLD10",
                user,
                new BigDecimal("200.00")
        )

        then:
        def exception = thrown(BusinessException)

        exception.message == "Promo kodun istifadə müddəti bitib"

        0 * promotionUsageRepository.existsByPromotionIdAndUserId(_, _)
    }
}