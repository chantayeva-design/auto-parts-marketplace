package com.example.autopartsmarketplace.order.controller;

import com.example.autopartsmarketplace.constants.ApiPaths;
import com.example.autopartsmarketplace.response.ApiResponse;
import com.example.autopartsmarketplace.order.dto.OrderResponseDto;
import com.example.autopartsmarketplace.order.dto.UpdateOrderStatusRequestDto;
import com.example.autopartsmarketplace.order.service.OrderService;
import com.example.autopartsmarketplace.user.entity.UserEntity;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.seller + "/orders")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('SELLER')")
public class SellerOrderController {

    private final OrderService orderService;

    @PatchMapping("/{orderId}/status")
    public ApiResponse<OrderResponseDto> updateOrderStatus(
            @AuthenticationPrincipal UserEntity sellerEntity,
            @PathVariable
            @Positive(message = "Sifariş id müsbət rəqəm olmalıdır")
            Long orderId,
            @Valid @RequestBody
            UpdateOrderStatusRequestDto requestDto
    ) {
        return ApiResponse.success(
                orderService.updateOrderStatusBySeller(
                        sellerEntity,
                        orderId,
                        requestDto.getStatus()
                ),
                "Sifariş statusu yeniləndi"
        );
    }
}
