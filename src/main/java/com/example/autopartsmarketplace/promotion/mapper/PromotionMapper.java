package com.example.autopartsmarketplace.promotion.mapper;

import com.example.autopartsmarketplace.mapper.GlobalMapperConfig;
import com.example.autopartsmarketplace.promotion.dto.PromotionResponseDto;
import com.example.autopartsmarketplace.promotion.entity.PromotionEntity;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class)
public interface PromotionMapper {

    PromotionResponseDto toResponseDto(
            PromotionEntity promotionEntity
    );
}