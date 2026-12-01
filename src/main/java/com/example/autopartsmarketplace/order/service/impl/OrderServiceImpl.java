package com.example.autopartsmarketplace.order.service.impl;

import com.example.autopartsmarketplace.cart.entity.CartItemEntity;
import com.example.autopartsmarketplace.cart.repository.CartItemRepository;
import com.example.autopartsmarketplace.exception.BusinessException;
import com.example.autopartsmarketplace.exception.ResourceNotFoundException;
import com.example.autopartsmarketplace.enums.OrderStatus;
import com.example.autopartsmarketplace.order.dto.OrderItemResponseDto;
import com.example.autopartsmarketplace.order.dto.OrderResponseDto;
import com.example.autopartsmarketplace.order.entity.CustomerOrderEntity;
import com.example.autopartsmarketplace.order.entity.OrderItemEntity;
import com.example.autopartsmarketplace.order.mapper.OrderMapper;
import com.example.autopartsmarketplace.order.repository.CustomerOrderRepository;
import com.example.autopartsmarketplace.order.repository.OrderItemRepository;
import com.example.autopartsmarketplace.store.entity.StoreOfferEntity;
import com.example.autopartsmarketplace.store.repository.StoreOfferRepository;
import com.example.autopartsmarketplace.user.entity.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.autopartsmarketplace.wallet.service.WalletService;
import com.example.autopartsmarketplace.address.entity.UserAddressEntity;
import com.example.autopartsmarketplace.address.service.UserAddressService;
import com.example.autopartsmarketplace.order.dto.CheckoutRequestDto;
import com.example.autopartsmarketplace.promotion.service.PromotionService;
import com.example.autopartsmarketplace.promotion.service.model.PromotionApplication;
import lombok.extern.slf4j.Slf4j;
import com.example.autopartsmarketplace.order.service.OrderService;

import java.math.BigDecimal;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final CartItemRepository cartItemRepository;
    private final CustomerOrderRepository customerOrderRepository;
    private final OrderItemRepository orderItemRepository;
    private final StoreOfferRepository storeOfferRepository;
    private final OrderMapper orderMapper;
    private final WalletService walletService;
    private final UserAddressService userAddressService;
    private final PromotionService promotionService;

    @Override
    @Transactional
    public OrderResponseDto checkout(
            UserEntity userEntity,
            CheckoutRequestDto requestDto
    ) {
        List<CartItemEntity> cartItems =
                cartItemRepository.findAllByUserIdAndDeletedFalse(
                        userEntity.getId()
                );
        log.info(
                "Checkout started: userId={}, cartItems={}",
                userEntity.getId(),
                cartItems.size()
        );
        log.warn(
                "Checkout rejected because cart is empty: userId={}",
                userEntity.getId()
        );
        if (cartItems.isEmpty()) {
            throw new BusinessException("Səbət boşdur");
        }

        validateCartItems(cartItems);

        BigDecimal subtotalPrice = cartItems.stream()
                .map(cartItem -> cartItem.getStoreOffer()
                        .getPrice()
                        .multiply(
                                BigDecimal.valueOf(
                                        cartItem.getQuantity()
                                )
                        )
                )
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        UserAddressEntity addressEntity =
                userAddressService.getAddressForCheckout(
                        userEntity,
                        requestDto.getAddressId()
                );

        PromotionApplication promotionApplication = null;
        BigDecimal discountAmount = BigDecimal.ZERO;
        String promotionCode = null;

        boolean promoCodeExists = requestDto.getPromoCode() != null
                && !requestDto.getPromoCode().isBlank();

        if (promoCodeExists) {
            promotionApplication = promotionService.applyPromotion(
                    requestDto.getPromoCode(),
                    userEntity,
                    subtotalPrice
            );

            discountAmount =
                    promotionApplication.getDiscountAmount();

            promotionCode = promotionApplication
                    .getPromotionEntity()
                    .getCode();
        }

        BigDecimal totalPrice = subtotalPrice.subtract(
                discountAmount
        );

        CustomerOrderEntity customerOrderEntity =
                new CustomerOrderEntity();

        customerOrderEntity.setCustomer(userEntity);
        customerOrderEntity.setStatus(OrderStatus.CREATED);
        customerOrderEntity.setSubtotalPrice(subtotalPrice);
        customerOrderEntity.setDiscountAmount(discountAmount);
        customerOrderEntity.setPromotionCode(promotionCode);
        customerOrderEntity.setTotalPrice(totalPrice);

        customerOrderEntity.setDeliveryTitle(
                addressEntity.getTitle()
        );
        customerOrderEntity.setDeliveryCity(
                addressEntity.getCity()
        );
        customerOrderEntity.setDeliveryAddressLine(
                addressEntity.getAddressLine()
        );
        customerOrderEntity.setDeliveryLatitude(
                addressEntity.getLatitude()
        );
        customerOrderEntity.setDeliveryLongitude(
                addressEntity.getLongitude()
        );

        CustomerOrderEntity savedOrder =
                customerOrderRepository.save(customerOrderEntity);

        if (promotionApplication != null) {
            promotionService.registerUsage(
                    promotionApplication,
                    userEntity,
                    savedOrder
            );
        }

        walletService.chargeForOrder(
                userEntity,
                savedOrder,
                totalPrice
        );

        List<OrderItemEntity> orderItems = cartItems.stream()
                .map(cartItem -> createOrderItem(
                        savedOrder,
                        cartItem
                ))
                .toList();

        orderItemRepository.saveAll(orderItems);

        decreaseStock(cartItems);

        cartItems.forEach(CartItemEntity::markDeleted);
        cartItemRepository.saveAll(cartItems);
        log.info(
                "Order created: orderId={}, userId={}, totalPrice={}, discountAmount={}",
                savedOrder.getId(),
                userEntity.getId(),
                totalPrice,
                discountAmount
        );

        return createOrderResponse(savedOrder, orderItems);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponseDto> getMyOrders(
            UserEntity userEntity
    ) {
        return customerOrderRepository
                .findAllByCustomerIdOrderByCreatedAtDesc(
                        userEntity.getId()
                )
                .stream()
                .map(this::createOrderResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponseDto getMyOrderById(
            UserEntity userEntity,
            Long orderId
    ) {
        CustomerOrderEntity customerOrderEntity =
                customerOrderRepository.findById(orderId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Sifariş tapılmadı"
                                )
                        );

        if (!customerOrderEntity.getCustomer()
                .getId()
                .equals(userEntity.getId())) {
            throw new ResourceNotFoundException(
                    "Sifariş tapılmadı"
            );
        }

        return createOrderResponse(customerOrderEntity);
    }

    private void validateCartItems(
            List<CartItemEntity> cartItems
    ) {
        for (CartItemEntity cartItem : cartItems) {
            StoreOfferEntity storeOffer =
                    cartItem.getStoreOffer();

            if (!storeOffer.getActive()) {
                throw new BusinessException(
                        storeOffer.getPart().getName()
                                + " artıq satışda deyil"
                );
            }

            if (storeOffer.getStockQuantity()
                    < cartItem.getQuantity()) {
                throw new BusinessException(
                        storeOffer.getPart().getName()
                                + " üçün stok kifayət deyil"
                );
            }
        }
    }

    private OrderItemEntity createOrderItem(
            CustomerOrderEntity customerOrderEntity,
            CartItemEntity cartItemEntity
    ) {
        OrderItemEntity orderItemEntity =
                new OrderItemEntity();

        orderItemEntity.setOrder(customerOrderEntity);
        orderItemEntity.setStoreOffer(
                cartItemEntity.getStoreOffer()
        );
        orderItemEntity.setQuantity(cartItemEntity.getQuantity());
        orderItemEntity.setUnitPrice(
                cartItemEntity.getStoreOffer().getPrice()
        );

        return orderItemEntity;
    }

    private void restoreStock(
            List<OrderItemEntity> orderItems
    ) {
        for (OrderItemEntity orderItem : orderItems) {
            StoreOfferEntity storeOfferEntity =
                    orderItem.getStoreOffer();

            int restoredStock = storeOfferEntity
                    .getStockQuantity()
                    + orderItem.getQuantity();

            storeOfferEntity.setStockQuantity(restoredStock);

            storeOfferRepository.save(storeOfferEntity);
        }
    }

    private void decreaseStock(
            List<CartItemEntity> cartItems
    ) {
        for (CartItemEntity cartItem : cartItems) {
            StoreOfferEntity storeOffer =
                    cartItem.getStoreOffer();

            int remainingStock = storeOffer.getStockQuantity()
                    - cartItem.getQuantity();

            storeOffer.setStockQuantity(remainingStock);

            storeOfferRepository.save(storeOffer);
        }
    }

    private OrderResponseDto createOrderResponse(
            CustomerOrderEntity customerOrderEntity
    ) {
        List<OrderItemEntity> orderItems =
                orderItemRepository.findAllByOrderId(
                        customerOrderEntity.getId()
                );

        return createOrderResponse(
                customerOrderEntity,
                orderItems
        );
    }

    private OrderResponseDto createOrderResponse(
            CustomerOrderEntity customerOrderEntity,
            List<OrderItemEntity> orderItems
    ) {
        List<OrderItemResponseDto> itemResponseDtos =
                orderItems.stream()
                        .map(orderMapper::toItemResponseDto)
                        .peek(this::setItemTotal)
                        .toList();

        OrderResponseDto responseDto = new OrderResponseDto();

        responseDto.setId(customerOrderEntity.getId());
        responseDto.setStatus(customerOrderEntity.getStatus());
        responseDto.setTotalPrice(
                customerOrderEntity.getTotalPrice()
        );
        responseDto.setSubtotalPrice(
                customerOrderEntity.getSubtotalPrice()
        );
        responseDto.setDiscountAmount(
                customerOrderEntity.getDiscountAmount()
        );
        responseDto.setPromotionCode(
                customerOrderEntity.getPromotionCode()
        );
        responseDto.setDeliveryTitle(
                customerOrderEntity.getDeliveryTitle()
        );
        responseDto.setDeliveryCity(
                customerOrderEntity.getDeliveryCity()
        );
        responseDto.setDeliveryAddressLine(
                customerOrderEntity.getDeliveryAddressLine()
        );
        responseDto.setDeliveryLatitude(
                customerOrderEntity.getDeliveryLatitude()
        );
        responseDto.setDeliveryLongitude(
                customerOrderEntity.getDeliveryLongitude()
        );
        responseDto.setCreatedAt(
                customerOrderEntity.getCreatedAt()
        );
        responseDto.setItems(itemResponseDtos);

        return responseDto;
    }

    private void setItemTotal(
            OrderItemResponseDto responseDto
    ) {
        BigDecimal itemTotal = responseDto.getUnitPrice()
                .multiply(
                        BigDecimal.valueOf(
                                responseDto.getQuantity()
                        )
                );

        responseDto.setItemTotal(itemTotal);
    }

    @Override
    @Transactional
    public OrderResponseDto cancelOrder(
            UserEntity userEntity,
            Long orderId
    ) {
        CustomerOrderEntity customerOrderEntity =
                customerOrderRepository.findById(orderId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Sifariş tapılmadı"
                                )
                        );

        if (!customerOrderEntity.getCustomer()
                .getId()
                .equals(userEntity.getId())) {
            throw new ResourceNotFoundException(
                    "Sifariş tapılmadı"
            );
        }

        if (customerOrderEntity.getStatus()
                != OrderStatus.CREATED) {
            throw new BusinessException(
                    "Yalnız yaradılmış sifariş ləğv edilə bilər"
            );
        }

        List<OrderItemEntity> orderItems = orderItemRepository
                .findAllByOrderId(orderId);

        restoreStock(orderItems);

        customerOrderEntity.setStatus(OrderStatus.CANCELLED);
        customerOrderRepository.save(customerOrderEntity);

        walletService.refundForOrder(
                userEntity,
                customerOrderEntity,
                customerOrderEntity.getTotalPrice()
        );

        log.info(
                "Order cancelled: orderId={}, userId={}, refundAmount={}",
                orderId,
                userEntity.getId(),
                customerOrderEntity.getTotalPrice()
        );

        return createOrderResponse(
                customerOrderEntity,
                orderItems
        );
    }

    @Override
    @Transactional
    public OrderResponseDto updateOrderStatusBySeller(
            UserEntity sellerEntity,
            Long orderId,
            OrderStatus newStatus
    ) {
        CustomerOrderEntity customerOrderEntity =
                customerOrderRepository.findById(orderId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Sifariş tapılmadı"
                                )
                        );

        boolean sellerHasOrderItem =
                orderItemRepository
                        .existsByOrderIdAndStoreOfferStoreSellerId(
                                orderId,
                                sellerEntity.getId()
                        );

        if (!sellerHasOrderItem) {
            throw new BusinessException(
                    "Bu sifarişi idarə etmək hüququnuz yoxdur"
            );
        }

        validateStatusTransition(
                customerOrderEntity.getStatus(),
                newStatus
        );
        customerOrderEntity.setStatus(newStatus);

        return createOrderResponse(customerOrderEntity);
    }

    private void validateStatusTransition(
            OrderStatus currentStatus,
            OrderStatus newStatus
    ) {
        boolean validTransition =
                (currentStatus == OrderStatus.CREATED
                        && newStatus == OrderStatus.CONFIRMED)
                        || (currentStatus == OrderStatus.CONFIRMED
                        && newStatus == OrderStatus.READY)
                        || (currentStatus == OrderStatus.READY
                        && newStatus == OrderStatus.DELIVERED);

        if (!validTransition) {
            throw new BusinessException(
                    "Bu status keçidinə icazə verilmir"
            );
        }
    }
}