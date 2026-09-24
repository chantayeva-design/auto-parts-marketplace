package com.example.autopartsmarketplace.catalog.mapper;
import com.example.autopartsmarketplace.catalog.dto.CarBrandResponseDto;
import com.example.autopartsmarketplace.catalog.dto.CarModelResponseDto;
import com.example.autopartsmarketplace.catalog.entity.CarBrandEntity;
import com.example.autopartsmarketplace.catalog.entity.CarModelEntity;
import com.example.autopartsmarketplace.mapper.GlobalMapperConfig;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = GlobalMapperConfig.class)
public interface CarMapper {

    CarBrandResponseDto toBrandResponseDto(
            CarBrandEntity carBrandEntity
    );

    @Mapping(source = "brand.id", target = "brandId")
    @Mapping(source = "brand.name", target = "brandName")
    CarModelResponseDto toModelResponseDto(
            CarModelEntity carModelEntity
    );
}
