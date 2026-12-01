package com.example.autopartsmarketplace.address.service;

import com.example.autopartsmarketplace.address.dto.CreateUserAddressRequestDto;
import com.example.autopartsmarketplace.address.dto.UserAddressResponseDto;
import com.example.autopartsmarketplace.user.entity.UserEntity;
import com.example.autopartsmarketplace.address.entity.UserAddressEntity;

import java.util.List;

public interface UserAddressService {

    UserAddressResponseDto createAddress(
            UserEntity userEntity,
            CreateUserAddressRequestDto requestDto
    );

    List<UserAddressResponseDto> getMyAddresses(
            UserEntity userEntity
    );

    UserAddressResponseDto setDefaultAddress(
            UserEntity userEntity,
            Long addressId
    );

    void deleteAddress(
            UserEntity userEntity,
            Long addressId
    );

    UserAddressEntity getAddressForCheckout(
            UserEntity userEntity,
            Long addressId
    );
}
