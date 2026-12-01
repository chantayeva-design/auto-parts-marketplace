package com.example.autopartsmarketplace.promotion.service;

import com.example.autopartsmarketplace.order.entity.CustomerOrderEntity;
import com.example.autopartsmarketplace.promotion.dto.CreatePromotionRequestDto;
import com.example.autopartsmarketplace.promotion.dto.PromotionResponseDto;
import com.example.autopartsmarketplace.promotion.service.model.PromotionApplication;
import com.example.autopartsmarketplace.user.entity.UserEntity;

import java.math.BigDecimal;

public interface PromotionService {

    PromotionResponseDto createPromotion(
            CreatePromotionRequestDto requestDto
    );

    PromotionApplication applyPromotion(
            String promoCode,
            UserEntity userEntity,
            BigDecimal subtotalPrice
    );

    void registerUsage(
            PromotionApplication promotionApplication,
            UserEntity userEntity,
            CustomerOrderEntity orderEntity
    );
}