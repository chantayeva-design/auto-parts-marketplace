package com.example.autopartsmarketplace.promotion.service.model;

import com.example.autopartsmarketplace.promotion.entity.PromotionEntity;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@AllArgsConstructor
public class PromotionApplication {

    private PromotionEntity promotionEntity;
    private BigDecimal discountAmount;
}
