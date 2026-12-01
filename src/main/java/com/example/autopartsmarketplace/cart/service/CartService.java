package com.example.autopartsmarketplace.cart.service;


import com.example.autopartsmarketplace.cart.dto.AddCartItemRequestDto;
import com.example.autopartsmarketplace.cart.dto.CartResponseDto;
import com.example.autopartsmarketplace.cart.dto.UpdateCartItemQuantityRequestDto;
import com.example.autopartsmarketplace.user.entity.UserEntity;

public interface CartService {

    CartResponseDto addItem(
            UserEntity userEntity,
            AddCartItemRequestDto requestDto
    );

    CartResponseDto getCart(UserEntity userEntity);

    CartResponseDto updateItemQuantity(
            UserEntity userEntity,
            Long cartItemId,
            UpdateCartItemQuantityRequestDto requestDto
    );

    void deleteItem(
            UserEntity userEntity,
            Long cartItemId
    );
}
