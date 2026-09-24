package com.example.autopartsmarketplace.store.mapper;

import com.example.autopartsmarketplace.mapper.GlobalMapperConfig;
import com.example.autopartsmarketplace.store.dto.StoreOfferResponseDto;
import com.example.autopartsmarketplace.store.entity.StoreOfferEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = GlobalMapperConfig.class)
public interface StoreOfferMapper {

    @Mapping(source = "part.id", target = "partId")
    @Mapping(source = "part.name", target = "partName")

    @Mapping(source = "store.id", target = "storeId")
    @Mapping(source = "store.name", target = "storeName")
    @Mapping(source = "store.address", target = "storeAddress")
    @Mapping(source = "store.latitude", target = "storeLatitude")
    @Mapping(source = "store.longitude", target = "storeLongitude")

    StoreOfferResponseDto toResponseDto(
            StoreOfferEntity storeOfferEntity
    );
}
