package com.example.autopartsmarketplace.order.service;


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

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final CartItemRepository cartItemRepository;
    private final CustomerOrderRepository customerOrderRepository;
    private final OrderItemRepository orderItemRepository;
    private final StoreOfferRepository storeOfferRepository;
    private final OrderMapper orderMapper;

    @Transactional
    public OrderResponseDto checkout(UserEntity userEntity) {
        List<CartItemEntity> cartItems =
                cartItemRepository.findAllByUserId(userEntity.getId());

        if (cartItems.isEmpty()) {
            throw new BusinessException("Səbət boşdur");
        }

        validateCartItems(cartItems);

        BigDecimal totalPrice = cartItems.stream()
                .map(cartItem -> cartItem.getStoreOffer()
                        .getPrice()
                        .multiply(
                                BigDecimal.valueOf(
                                        cartItem.getQuantity()
                                )
                        )
                )
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        CustomerOrderEntity customerOrderEntity =
                new CustomerOrderEntity();

        customerOrderEntity.setCustomer(userEntity);
        customerOrderEntity.setStatus(OrderStatus.CREATED);
        customerOrderEntity.setTotalPrice(totalPrice);

        CustomerOrderEntity savedOrder =
                customerOrderRepository.save(customerOrderEntity);

        List<OrderItemEntity> orderItems = cartItems.stream()
                .map(cartItem -> createOrderItem(
                        savedOrder,
                        cartItem
                ))
                .toList();

        orderItemRepository.saveAll(orderItems);

        decreaseStock(cartItems);

        cartItemRepository.deleteAll(cartItems);

        return createOrderResponse(savedOrder, orderItems);
    }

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
                        && (newStatus == OrderStatus.CONFIRMED
                        || newStatus == OrderStatus.CANCELLED))
                        || (currentStatus == OrderStatus.CONFIRMED
                        && (newStatus == OrderStatus.READY
                        || newStatus == OrderStatus.CANCELLED))
                        || (currentStatus == OrderStatus.READY
                        && newStatus == OrderStatus.DELIVERED);

        if (!validTransition) {
            throw new BusinessException(
                    "Bu status keçidinə icazə verilmir"
            );
        }
    }
}