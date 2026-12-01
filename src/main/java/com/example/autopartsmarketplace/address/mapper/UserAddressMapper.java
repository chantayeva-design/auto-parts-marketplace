package com.example.autopartsmarketplace.address.mapper;

import com.example.autopartsmarketplace.address.dto.UserAddressResponseDto;
import com.example.autopartsmarketplace.address.entity.UserAddressEntity;
import com.example.autopartsmarketplace.mapper.GlobalMapperConfig;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class)
public interface UserAddressMapper {

    UserAddressResponseDto toResponseDto(
            UserAddressEntity addressEntity
    );
}