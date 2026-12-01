package com.example.autopartsmarketplace.cart.service

import com.example.autopartsmarketplace.cart.dto.AddCartItemRequestDto
import com.example.autopartsmarketplace.cart.dto.CartItemResponseDto
import com.example.autopartsmarketplace.cart.entity.CartItemEntity
import com.example.autopartsmarketplace.cart.mapper.CartMapper
import com.example.autopartsmarketplace.cart.repository.CartItemRepository
import com.example.autopartsmarketplace.cart.service.impl.CartServiceImpl
import com.example.autopartsmarketplace.exception.BusinessException
import com.example.autopartsmarketplace.store.entity.StoreOfferEntity
import com.example.autopartsmarketplace.store.repository.StoreOfferRepository
import com.example.autopartsmarketplace.user.entity.UserEntity
import spock.lang.Specification

import java.math.BigDecimal
import java.util.Optional

class CartServiceSpec extends Specification {

    CartItemRepository cartItemRepository = Mock()
    StoreOfferRepository storeOfferRepository = Mock()
    CartMapper cartMapper = Mock()

    CartService cartService = new CartServiceImpl(
            cartItemRepository,
            storeOfferRepository,
            cartMapper
    )

    def "should add item to cart when stock is enough"() {
        given:
        def user = new UserEntity()
        user.setId(1L)

        def storeOffer = new StoreOfferEntity()
        storeOffer.setId(1L)
        storeOffer.setActive(true)
        storeOffer.setPrice(new BigDecimal("45.00"))
        storeOffer.setStockQuantity(10)

        def requestDto = new AddCartItemRequestDto()
        requestDto.setStoreOfferId(1L)
        requestDto.setQuantity(2)

        def cartItem = new CartItemEntity()
        cartItem.setId(1L)
        cartItem.setUser(user)
        cartItem.setStoreOffer(storeOffer)
        cartItem.setQuantity(2)

        def itemResponseDto = new CartItemResponseDto()
        itemResponseDto.setId(1L)
        itemResponseDto.setStoreOfferId(1L)
        itemResponseDto.setPrice(new BigDecimal("45.00"))
        itemResponseDto.setQuantity(2)

        storeOfferRepository.findById(1L) >> Optional.of(storeOffer)

        cartItemRepository.findByUserIdAndStoreOfferId(
                1L,
                1L
        ) >> Optional.empty()

        cartItemRepository.findAllByUserIdAndDeletedFalse(1L) >> [cartItem]

        cartMapper.toResponseDto(_ as CartItemEntity) >> itemResponseDto

        when:
        def result = cartService.addItem(user, requestDto)

        then:
        result.items.size() == 1
        result.items[0].itemTotal == new BigDecimal("90.00")
        result.totalPrice == new BigDecimal("90.00")

        1 * cartItemRepository.save({
            it.user == user
            it.storeOffer == storeOffer
            it.quantity == 2
        })
    }

    def "should throw exception when requested quantity exceeds stock"() {
        given:
        def user = new UserEntity()
        user.setId(1L)

        def storeOffer = new StoreOfferEntity()
        storeOffer.setId(1L)
        storeOffer.setActive(true)
        storeOffer.setStockQuantity(1)

        def requestDto = new AddCartItemRequestDto()
        requestDto.setStoreOfferId(1L)
        requestDto.setQuantity(2)

        storeOfferRepository.findById(1L) >> Optional.of(storeOffer)

        cartItemRepository.findByUserIdAndStoreOfferId(
                1L,
                1L
        ) >> Optional.empty()

        when:
        cartService.addItem(user, requestDto)

        then:
        def exception = thrown(BusinessException)

        exception.message == "Stokda kifayət qədər məhsul yoxdur"

        0 * cartItemRepository.save(_)
    }
}
