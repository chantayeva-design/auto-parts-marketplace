package com.example.autopartsmarketplace.message.service;
import com.example.autopartsmarketplace.message.dto.MessageResponseDto;
import com.example.autopartsmarketplace.message.dto.SendMessageRequestDto;
import com.example.autopartsmarketplace.response.PageResponseDto;
import com.example.autopartsmarketplace.user.entity.UserEntity;

public interface MarketplaceMessageService {

    MessageResponseDto sendMessage(
            UserEntity senderEntity,
            SendMessageRequestDto requestDto
    );

    PageResponseDto<MessageResponseDto> getConversation(
            UserEntity currentUserEntity,
            Long otherUserId,
            int page,
            int size
    );
}