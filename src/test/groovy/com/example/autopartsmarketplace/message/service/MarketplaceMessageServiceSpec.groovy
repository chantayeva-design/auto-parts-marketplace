package com.example.autopartsmarketplace.message.service;

import com.example.autopartsmarketplace.enums.Role
import com.example.autopartsmarketplace.exception.BusinessException
import com.example.autopartsmarketplace.message.dto.MessageResponseDto
import com.example.autopartsmarketplace.message.dto.SendMessageRequestDto
import com.example.autopartsmarketplace.message.entity.MarketplaceMessageEntity
import com.example.autopartsmarketplace.message.mapper.MarketplaceMessageMapper
import com.example.autopartsmarketplace.message.repository.MarketplaceMessageRepository
import com.example.autopartsmarketplace.message.service.impl.MarketplaceMessageServiceImpl
import com.example.autopartsmarketplace.user.entity.UserEntity
import com.example.autopartsmarketplace.user.repository.UserRepository
import spock.lang.Specification

import java.util.Optional
import java.util.Set

class MarketplaceMessageServiceSpec extends Specification {

    MarketplaceMessageRepository messageRepository = Mock()
    UserRepository userRepository = Mock()
    MarketplaceMessageMapper messageMapper = Mock()

    MarketplaceMessageService messageService =
            new MarketplaceMessageServiceImpl(
                    messageRepository,
                    userRepository,
                    messageMapper
            )

    def "should save message when recipient is seller"() {
        given:
        def customer = new UserEntity()
        customer.setId(1L)
        customer.setRoles(Set.of(Role.CUSTOMER))

        def seller = new UserEntity()
        seller.setId(2L)
        seller.setRoles(Set.of(Role.SELLER))

        def requestDto = new SendMessageRequestDto()
        requestDto.setRecipientId(2L)
        requestDto.setText("Salam, məhsul stokda var?")

        def responseDto = new MessageResponseDto()
        responseDto.setId(1L)
        responseDto.setText("Salam, məhsul stokda var?")

        userRepository.findById(2L) >> Optional.of(seller)

        messageMapper.toResponseDto(
                _ as MarketplaceMessageEntity
        ) >> responseDto

        when:
        def result = messageService.sendMessage(
                customer,
                requestDto
        )

        then:
        result == responseDto

        1 * messageRepository.save({
                it.sender == customer
                it.recipient == seller
                it.text == "Salam, məhsul stokda var?"
        }) >> { MarketplaceMessageEntity savedMessage ->
                savedMessage.setId(1L)
                savedMessage
        }
    }

    def "should reject message between two customers"() {
        given:
        def firstCustomer = new UserEntity()
        firstCustomer.setId(1L)
        firstCustomer.setRoles(Set.of(Role.CUSTOMER))

        def secondCustomer = new UserEntity()
        secondCustomer.setId(2L)
        secondCustomer.setRoles(Set.of(Role.CUSTOMER))

        def requestDto = new SendMessageRequestDto()
        requestDto.setRecipientId(2L)
        requestDto.setText("Salam")

        userRepository.findById(2L) >>
                Optional.of(secondCustomer)

        when:
        messageService.sendMessage(
                firstCustomer,
                requestDto
        )

        then:
        def exception = thrown(BusinessException)

        exception.message ==
                "Mesaj yalnız alıcı və satıcı arasında göndərilə bilər"

        0 * messageRepository.save(_)
    }
}