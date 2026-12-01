package com.example.autopartsmarketplace.message.service.impl;

import com.example.autopartsmarketplace.enums.Role;
import com.example.autopartsmarketplace.exception.BusinessException;
import com.example.autopartsmarketplace.exception.ResourceNotFoundException;
import com.example.autopartsmarketplace.message.dto.MessageResponseDto;
import com.example.autopartsmarketplace.message.dto.SendMessageRequestDto;
import com.example.autopartsmarketplace.message.entity.MarketplaceMessageEntity;
import com.example.autopartsmarketplace.message.mapper.MarketplaceMessageMapper;
import com.example.autopartsmarketplace.message.repository.MarketplaceMessageRepository;
import com.example.autopartsmarketplace.message.service.MarketplaceMessageService;
import com.example.autopartsmarketplace.response.PageResponseDto;
import com.example.autopartsmarketplace.user.entity.UserEntity;
import com.example.autopartsmarketplace.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MarketplaceMessageServiceImpl
        implements MarketplaceMessageService {

    private final MarketplaceMessageRepository messageRepository;
    private final UserRepository userRepository;
    private final MarketplaceMessageMapper messageMapper;

    @Override
    @Transactional
    public MessageResponseDto sendMessage(
            UserEntity senderEntity,
            SendMessageRequestDto requestDto
    ) {
        UserEntity recipientEntity = userRepository
                .findById(requestDto.getRecipientId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Alıcı tapılmadı"
                ));

        if (senderEntity.getId().equals(recipientEntity.getId())) {
            throw new BusinessException(
                    "Özünüzə mesaj göndərə bilməzsiniz"
            );
        }

        boolean senderIsSeller = senderEntity.getRoles()
                .contains(Role.SELLER);

        boolean recipientIsSeller = recipientEntity.getRoles()
                .contains(Role.SELLER);

        if (!senderIsSeller && !recipientIsSeller) {
            throw new BusinessException(
                    "Mesaj yalnız alıcı və satıcı arasında göndərilə bilər"
            );
        }

        MarketplaceMessageEntity messageEntity =
                new MarketplaceMessageEntity();

        messageEntity.setSender(senderEntity);
        messageEntity.setRecipient(recipientEntity);
        messageEntity.setText(requestDto.getText().trim());

        MarketplaceMessageEntity savedMessage =
                messageRepository.save(messageEntity);

        return messageMapper.toResponseDto(savedMessage);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseDto<MessageResponseDto> getConversation(
            UserEntity currentUserEntity,
            Long otherUserId,
            int page,
            int size
    ) {
        if (!userRepository.existsById(otherUserId)) {
            throw new ResourceNotFoundException(
                    "İstifadəçi tapılmadı"
            );
        }

        Pageable pageable = PageRequest.of(page, size);

        Page<MarketplaceMessageEntity> messagesPage =
                messageRepository.findConversation(
                        currentUserEntity.getId(),
                        otherUserId,
                        pageable
                );

        return new PageResponseDto<>(
                messagesPage.getContent()
                        .stream()
                        .map(messageMapper::toResponseDto)
                        .toList(),
                messagesPage.getNumber(),
                messagesPage.getSize(),
                messagesPage.getTotalElements(),
                messagesPage.getTotalPages(),
                messagesPage.hasNext()
        );
    }
}