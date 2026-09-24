package com.example.autopartsmarketplace.message.service;

import com.example.autopartsmarketplace.exception.BusinessException;
import com.example.autopartsmarketplace.exception.ResourceNotFoundException;
import com.example.autopartsmarketplace.enums.Role;
import com.example.autopartsmarketplace.message.dto.MessageResponseDto;
import com.example.autopartsmarketplace.message.dto.SendMessageRequestDto;
import com.example.autopartsmarketplace.message.entity.MarketplaceMessageEntity;
import com.example.autopartsmarketplace.message.mapper.MarketplaceMessageMapper;
import com.example.autopartsmarketplace.message.repository.MarketplaceMessageRepository;
import com.example.autopartsmarketplace.user.entity.UserEntity;
import com.example.autopartsmarketplace.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MarketplaceMessageService {

    private final MarketplaceMessageRepository messageRepository;
    private final UserRepository userRepository;
    private final MarketplaceMessageMapper messageMapper;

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

    @Transactional(readOnly = true)
    public List<MessageResponseDto> getConversation(
            UserEntity currentUserEntity,
            Long otherUserId
    ) {
        boolean userExists = userRepository.existsById(otherUserId);

        if (!userExists) {
            throw new ResourceNotFoundException(
                    "İstifadəçi tapılmadı"
            );
        }

        return messageRepository.findConversation(
                        currentUserEntity.getId(),
                        otherUserId
                )
                .stream()
                .map(messageMapper::toResponseDto)
                .toList();
    }
}