package com.example.autopartsmarketplace.store.service;

import com.example.autopartsmarketplace.store.dto.CreateStoreRequestDto;
import com.example.autopartsmarketplace.store.dto.StoreResponseDto;
import com.example.autopartsmarketplace.user.entity.UserEntity;

public interface StoreService {

    StoreResponseDto createStore(
            UserEntity sellerEntity,
            CreateStoreRequestDto requestDto
    );
}