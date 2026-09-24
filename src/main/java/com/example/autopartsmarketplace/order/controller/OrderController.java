package com.example.autopartsmarketplace.order.controller;
import com.example.autopartsmarketplace.constants.ApiPaths;
import com.example.autopartsmarketplace.response.ApiResponse;
import com.example.autopartsmarketplace.order.dto.OrderResponseDto;
import com.example.autopartsmarketplace.order.service.OrderService;
import com.example.autopartsmarketplace.user.entity.UserEntity;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import java.util.List;

@RestController
@RequestMapping(ApiPaths.orders)
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/checkout")
    public ResponseEntity<ApiResponse<OrderResponseDto>> checkout(
            @AuthenticationPrincipal UserEntity userEntity
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success(
                        orderService.checkout(userEntity),
                        "Sifariş uğurla yaradıldı"
                )
        );
    }

    @GetMapping
    public ApiResponse<List<OrderResponseDto>> getMyOrders(
            @AuthenticationPrincipal UserEntity userEntity
    ) {
        return ApiResponse.success(
                orderService.getMyOrders(userEntity),
                "Sifarişlərim"
        );
    }

    @GetMapping("/{orderId}")
    public ApiResponse<OrderResponseDto> getMyOrderById(
            @AuthenticationPrincipal UserEntity userEntity,
            @PathVariable
            @Positive(message = "Sifariş id müsbət rəqəm olmalıdır")
            Long orderId
    ) {
        return ApiResponse.success(
                orderService.getMyOrderById(
                        userEntity,
                        orderId
                ),
                "Sifariş məlumatları"
        );
    }
}
