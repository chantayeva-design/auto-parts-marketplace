package com.example.autopartsmarketplace.order.dto;


import com.example.autopartsmarketplace.enums.OrderStatus;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class OrderResponseDto {

    private Long id;
    private OrderStatus status;
    private BigDecimal totalPrice;
    private BigDecimal subtotalPrice;
    private BigDecimal discountAmount;
    private String promotionCode;
    private String deliveryTitle;
    private String deliveryCity;
    private String deliveryAddressLine;
    private Double deliveryLatitude;
    private Double deliveryLongitude;
    private LocalDateTime createdAt;
    private List<OrderItemResponseDto> items;
}