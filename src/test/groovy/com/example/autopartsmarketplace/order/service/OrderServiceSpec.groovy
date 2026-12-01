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
import com.example.autopartsmarketplace.wallet.service.WalletService
import com.example.autopartsmarketplace.address.entity.UserAddressEntity
import com.example.autopartsmarketplace.address.service.UserAddressService
import com.example.autopartsmarketplace.order.dto.CheckoutRequestDto
import com.example.autopartsmarketplace.promotion.service.PromotionService
import com.example.autopartsmarketplace.order.service.impl.OrderServiceImpl
import java.util.Optional

import java.math.BigDecimal
import java.time.LocalDateTime

class OrderServiceSpec extends Specification {

    CartItemRepository cartItemRepository = Mock()
    CustomerOrderRepository customerOrderRepository = Mock()
    OrderItemRepository orderItemRepository = Mock()
    StoreOfferRepository storeOfferRepository = Mock()
    OrderMapper orderMapper = Mock()
    WalletService walletService = Mock()
    UserAddressService userAddressService = Mock()
    PromotionService promotionService = Mock()


    OrderService orderService = new OrderServiceImpl(
            cartItemRepository,
            customerOrderRepository,
            orderItemRepository,
            storeOfferRepository,
            orderMapper,
            walletService,
            userAddressService,
            promotionService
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

        def address = new UserAddressEntity()
        address.setId(1L)
        address.setTitle("Ev")
        address.setCity("Bakı")
        address.setAddressLine("Nizami küçəsi 1")

        def checkoutRequest = new CheckoutRequestDto()
        checkoutRequest.setAddressId(1L)

        userAddressService.getAddressForCheckout(
                user,
                1L
        ) >> address

        def itemResponseDto = new OrderItemResponseDto()
        itemResponseDto.setId(1L)
        itemResponseDto.setPartName("Mühərrik yağı 5W-30")
        itemResponseDto.setStoreName("Baku Auto Parts")
        itemResponseDto.setQuantity(2)
        itemResponseDto.setUnitPrice(new BigDecimal("45.00"))

        cartItemRepository.findAllByUserIdAndDeletedFalse(1L) >> [cartItem]
        orderMapper.toItemResponseDto(_ as OrderItemEntity) >> itemResponseDto

        when:
        def result = orderService.checkout(user, checkoutRequest)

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

        1 * cartItemRepository.saveAll(_ as Iterable)
        1 * walletService.chargeForOrder(
                user,
                savedOrder,
                new BigDecimal("90.00")
        )
    }

    def "should throw exception when cart is empty"() {
        given:
        def user = new UserEntity()
        user.setId(1L)
        def checkoutRequest = new CheckoutRequestDto()

        cartItemRepository.findAllByUserIdAndDeletedFalse(1L) >> []

        when:
        orderService.checkout(user, checkoutRequest)

        then:
        def exception = thrown(BusinessException)

        exception.message == "Səbət boşdur"

        0 * customerOrderRepository.save(_)
        0 * orderItemRepository.saveAll(_)
        0 * storeOfferRepository.save(_)
        0 * walletService.chargeForOrder(_, _, _)
    }

    def "should cancel created order, restore stock and refund wallet"() {
        given:
        def user = new UserEntity()
        user.setId(1L)

        def storeOffer = new StoreOfferEntity()
        storeOffer.setId(5L)
        storeOffer.setStockQuantity(8)

        def order = new CustomerOrderEntity()
        order.setId(10L)
        order.setCustomer(user)
        order.setStatus(OrderStatus.CREATED)
        order.setTotalPrice(new BigDecimal("90.00"))

        def orderItem = new OrderItemEntity()
        orderItem.setId(1L)
        orderItem.setOrder(order)
        orderItem.setStoreOffer(storeOffer)
        orderItem.setQuantity(2)
        orderItem.setUnitPrice(new BigDecimal("45.00"))

        def itemResponseDto = new OrderItemResponseDto()
        itemResponseDto.setId(1L)
        itemResponseDto.setQuantity(2)
        itemResponseDto.setUnitPrice(new BigDecimal("45.00"))

        when:
        def result = orderService.cancelOrder(user, 10L)

        then:
        result.status == OrderStatus.CANCELLED
        result.totalPrice == new BigDecimal("90.00")

        1 * customerOrderRepository.findById(10L) >>
                Optional.of(order)

        1 * orderItemRepository.findAllByOrderId(10L) >>
                [orderItem]

        1 * storeOfferRepository.save({
            it.stockQuantity == 10
        }) >> { StoreOfferEntity savedOffer ->
            savedOffer
        }

        1 * customerOrderRepository.save({
            it.status == OrderStatus.CANCELLED
        }) >> { CustomerOrderEntity savedOrder ->
            savedOrder
        }

        1 * walletService.refundForOrder(
                user,
                order,
                new BigDecimal("90.00")
        )

        1 * orderMapper.toItemResponseDto(orderItem) >>
                itemResponseDto
    }

    def "should reject cancellation when order is not created"() {
        given:
        def user = new UserEntity()
        user.setId(1L)

        def order = new CustomerOrderEntity()
        order.setId(10L)
        order.setCustomer(user)
        order.setStatus(OrderStatus.CONFIRMED)

        when:
        orderService.cancelOrder(user, 10L)

        then:
        def exception = thrown(BusinessException)
        exception.message ==
                "Yalnız yaradılmış sifariş ləğv edilə bilər"

        1 * customerOrderRepository.findById(10L) >>
                Optional.of(order)

        0 * customerOrderRepository.save(_)
        0 * orderItemRepository._
        0 * storeOfferRepository._
        0 * walletService._
    }
}