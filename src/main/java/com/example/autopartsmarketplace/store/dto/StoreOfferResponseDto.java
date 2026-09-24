package com.example.autopartsmarketplace.store.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class StoreOfferResponseDto {

    private Long id;

    private Long partId;
    private String partName;

    private Long storeId;
    private String storeName;
    private String storeAddress;
    private Double storeLatitude;
    private Double storeLongitude;

    private BigDecimal price;
    private Integer stockQuantity;
    private Double distanceKm;
}
