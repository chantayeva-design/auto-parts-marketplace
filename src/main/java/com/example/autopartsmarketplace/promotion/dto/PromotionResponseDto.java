package com.example.autopartsmarketplace.promotion.dto;
import com.example.autopartsmarketplace.enums.PromotionType;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class PromotionResponseDto {

    private Long id;
    private String code;
    private PromotionType promotionType;
    private BigDecimal discountValue;
    private BigDecimal minimumOrderAmount;
    private LocalDateTime startsAt;
    private LocalDateTime endsAt;
    private Integer usageLimit;
    private Integer usageCount;
    private Boolean active;
    private LocalDateTime createdAt;
}