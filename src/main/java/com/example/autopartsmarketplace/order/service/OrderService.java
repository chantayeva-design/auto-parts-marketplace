package com.example.autopartsmarketplace.order.service;

import com.example.autopartsmarketplace.enums.OrderStatus;
import com.example.autopartsmarketplace.order.dto.CheckoutRequestDto;
import com.example.autopartsmarketplace.order.dto.OrderResponseDto;
import com.example.autopartsmarketplace.user.entity.UserEntity;

import java.util.List;

public interface OrderService {

    OrderResponseDto checkout(
            UserEntity userEntity,
            CheckoutRequestDto requestDto
    );

    List<OrderResponseDto> getMyOrders(
            UserEntity userEntity
    );

    OrderResponseDto getMyOrderById(
            UserEntity userEntity,
            Long orderId
    );

    OrderResponseDto updateOrderStatusBySeller(
            UserEntity sellerEntity,
            Long orderId,
            OrderStatus newStatus
    );

    OrderResponseDto cancelOrder(
            UserEntity userEntity,
            Long orderId
    );
}
