package com.example.autopartsmarketplace.order.service
import com.example.autopartsmarketplace.cart.entity.CartItemEntity
import com.example.autopartsmarketplace.cart.repository.CartItemRepository
import com.example.autopartsmarketplace.catalog.entity.PartEntity
import com.example.autopartsmarketplace.enums.OrderStatus
import com.example.autopartsmarketplace.exception.BusinessException
import com.example.autopartsmarketplace.order.dto.OrderItemResponseDto
import com.example.autopartsmarketplace.order.entity.CustomerOrderEntity
import com.example.autopartsmarketplace.order.entity.OrderItemEntity
import com.example.autopartsmarketplace.order.mapper.OrderMapper
import com.example.autopartsmarketplace.order.repository.CustomerOrderRepository
import com.example.autopartsmarketplace.order.repository.OrderItemRepository
import com.example.autopartsmarketplace.store.entity.StoreEntity
import com.example.autopartsmarketplace.store.entity.StoreOfferEntity
import com.example.autopartsmarketplace.store.repository.StoreOfferRepository
import com.example.autopartsmarketplace.user.entity.UserEntity
import spock.lang.Specification

import java.math.BigDecimal
import java.time.LocalDateTime

class OrderServiceSpec extends Specification {

    CartItemRepository cartItemRepository = Mock()
    CustomerOrderRepository customerOrderRepository = Mock()
    OrderItemRepository orderItemRepository = Mock()
    StoreOfferRepository storeOfferRepository = Mock()
    OrderMapper orderMapper = Mock()

    OrderService orderService = new OrderService(
            cartItemRepository,
            customerOrderRepository,
            orderItemRepository,
            storeOfferRepository,
            orderMapper
    )

    def "should create order and decrease stock when cart is valid"() {
        given:
        def user = new UserEntity()
        user.setId(1L)

        def part = new PartEntity()
        part.setName("Mühərrik yağı 5W-30")

        def store = new StoreEntity()
        store.setName("Baku Auto Parts")

        def storeOffer = new StoreOfferEntity()
        storeOffer.setId(1L)
        storeOffer.setPart(part)
        storeOffer.setStore(store)
        storeOffer.setPrice(new BigDecimal("45.00"))
        storeOffer.setStockQuantity(15)
        storeOffer.setActive(true)

        def cartItem = new CartItemEntity()
        cartItem.setId(1L)
        cartItem.setUser(user)
        cartItem.setStoreOffer(storeOffer)
        cartItem.setQuantity(2)

        def savedOrder = new CustomerOrderEntity()
        savedOrder.setId(1L)
        savedOrder.setCustomer(user)
        savedOrder.setStatus(OrderStatus.CREATED)
        savedOrder.setTotalPrice(new BigDecimal("90.00"))
        savedOrder.setCreatedAt(LocalDateTime.now())

        def itemResponseDto = new OrderItemResponseDto()
        itemResponseDto.setId(1L)
        itemResponseDto.setPartName("Mühərrik yağı 5W-30")
        itemResponseDto.setStoreName("Baku Auto Parts")
        itemResponseDto.setQuantity(2)
        itemResponseDto.setUnitPrice(new BigDecimal("45.00"))

        cartItemRepository.findAllByUserId(1L) >> [cartItem]
        orderMapper.toItemResponseDto(_ as OrderItemEntity) >> itemResponseDto

        when:
        def result = orderService.checkout(user)

        then:
        result.id == 1L
        result.status == OrderStatus.CREATED
        result.totalPrice == new BigDecimal("90.00")
        result.items.size() == 1
        result.items[0].itemTotal == new BigDecimal("90.00")

        1 * customerOrderRepository.save({
            it.customer == user
            it.status == OrderStatus.CREATED
            it.totalPrice == new BigDecimal("90.00")
        }) >> savedOrder

        1 * orderItemRepository.saveAll(_ as Iterable)
        1 * storeOfferRepository.save({
            it.stockQuantity == 13
        })

        1 * cartItemRepository.deleteAll(_ as Iterable)
    }

    def "should throw exception when cart is empty"() {
        given:
        def user = new UserEntity()
        user.setId(1L)

        cartItemRepository.findAllByUserId(1L) >> []

        when:
        orderService.checkout(user)

        then:
        def exception = thrown(BusinessException)

        exception.message == "Səbət boşdur"

        0 * customerOrderRepository.save(_)
        0 * orderItemRepository.saveAll(_)
        0 * storeOfferRepository.save(_)
    }
}