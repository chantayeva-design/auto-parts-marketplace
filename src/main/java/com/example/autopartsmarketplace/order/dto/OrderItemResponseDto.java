package com.example.autopartsmarketplace.order.dto;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class OrderItemResponseDto {

    private Long id;
    private String partName;
    private String storeName;

    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal itemTotal;
}