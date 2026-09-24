package com.example.autopartsmarketplace.message.mapper;


import com.example.autopartsmarketplace.mapper.GlobalMapperConfig;
import com.example.autopartsmarketplace.message.dto.MessageResponseDto;
import com.example.autopartsmarketplace.message.entity.MarketplaceMessageEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = GlobalMapperConfig.class)
public interface MarketplaceMessageMapper {

    @Mapping(source = "sender.id", target = "senderId")
    @Mapping(source = "sender.fullName", target = "senderName")
    @Mapping(source = "recipient.id", target = "recipientId")
    @Mapping(source = "recipient.fullName", target = "recipientName")
    MessageResponseDto toResponseDto(
            MarketplaceMessageEntity messageEntity
    );
}
