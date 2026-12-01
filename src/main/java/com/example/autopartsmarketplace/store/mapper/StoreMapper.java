package com.example.autopartsmarketplace.store.mapper;
import com.example.autopartsmarketplace.mapper.GlobalMapperConfig;
import com.example.autopartsmarketplace.store.dto.StoreResponseDto;
import com.example.autopartsmarketplace.store.entity.StoreEntity;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class)
public interface StoreMapper {

    StoreResponseDto toResponseDto(
            StoreEntity storeEntity
    );
}