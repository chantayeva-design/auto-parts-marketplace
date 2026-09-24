package com.example.autopartsmarketplace.order.mapper;

import com.example.autopartsmarketplace.mapper.GlobalMapperConfig;
import com.example.autopartsmarketplace.order.dto.OrderItemResponseDto;
import com.example.autopartsmarketplace.order.entity.OrderItemEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = GlobalMapperConfig.class)
public interface OrderMapper {

    @Mapping(source = "storeOffer.part.name", target = "partName")
    @Mapping(source = "storeOffer.store.name", target = "storeName")
    @Mapping(target = "itemTotal", ignore = true)
    OrderItemResponseDto toItemResponseDto(
            OrderItemEntity orderItemEntity
    );
}