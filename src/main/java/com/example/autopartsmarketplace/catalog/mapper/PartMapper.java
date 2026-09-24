package com.example.autopartsmarketplace.catalog.mapper;

import com.example.autopartsmarketplace.catalog.dto.PartResponseDto;
import com.example.autopartsmarketplace.catalog.entity.PartEntity;
import com.example.autopartsmarketplace.mapper.GlobalMapperConfig;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class)
public interface PartMapper {

    PartResponseDto toResponseDto(PartEntity partEntity);
}
