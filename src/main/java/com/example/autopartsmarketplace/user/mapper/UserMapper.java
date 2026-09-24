package com.example.autopartsmarketplace.user.mapper;

import com.example.autopartsmarketplace.mapper.GlobalMapperConfig;
import com.example.autopartsmarketplace.user.dto.UserResponseDto;
import com.example.autopartsmarketplace.user.entity.UserEntity;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class)
public interface UserMapper {

    UserResponseDto toResponseDto(UserEntity userEntity);
}
