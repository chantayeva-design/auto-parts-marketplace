package com.example.autopartsmarketplace.cart.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class CartItemResponseDto {

    private Long id;
    private Long storeOfferId;

    private String partName;
    private String storeName;

    private BigDecimal price;
    private Integer quantity;
    private BigDecimal itemTotal;
}
