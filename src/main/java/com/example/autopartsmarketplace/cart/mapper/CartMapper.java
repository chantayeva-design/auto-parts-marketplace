package com.example.autopartsmarketplace.cart.mapper;

import com.example.autopartsmarketplace.cart.dto.CartItemResponseDto;
import com.example.autopartsmarketplace.cart.entity.CartItemEntity;
import com.example.autopartsmarketplace.mapper.GlobalMapperConfig;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = GlobalMapperConfig.class)
public interface CartMapper {

    @Mapping(source = "storeOffer.id", target = "storeOfferId")
    @Mapping(source = "storeOffer.part.name", target = "partName")
    @Mapping(source = "storeOffer.store.name", target = "storeName")
    @Mapping(source = "storeOffer.price", target = "price")
    @Mapping(target = "itemTotal", ignore = true)
    CartItemResponseDto toResponseDto(
            CartItemEntity cartItemEntity
    );
}
