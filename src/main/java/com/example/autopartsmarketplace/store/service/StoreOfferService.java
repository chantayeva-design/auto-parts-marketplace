package com.example.autopartsmarketplace.store.service;

import com.example.autopartsmarketplace.enums.OfferSortType;
import com.example.autopartsmarketplace.response.PageResponseDto;
import com.example.autopartsmarketplace.store.dto.StoreOfferResponseDto;
import com.example.autopartsmarketplace.store.dto.CreateStoreOfferRequestDto;
import com.example.autopartsmarketplace.store.dto.UpdateStockRequestDto;
import com.example.autopartsmarketplace.user.entity.UserEntity;

import java.math.BigDecimal;

public interface StoreOfferService {

    PageResponseDto<StoreOfferResponseDto> getOffersByPart(
            Long partId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Double userLatitude,
            Double userLongitude,
            OfferSortType sortType,
            int page,
            int size
    );
    StoreOfferResponseDto createOffer(
            UserEntity sellerEntity,
            CreateStoreOfferRequestDto requestDto
    );

    StoreOfferResponseDto updateStock(
            UserEntity sellerEntity,
            Long offerId,
            UpdateStockRequestDto requestDto
    );
    void deleteOffer(
            UserEntity sellerEntity,
            Long offerId
    );
}
