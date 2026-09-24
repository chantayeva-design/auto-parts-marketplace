package com.example.autopartsmarketplace.cart.controller;

import com.example.autopartsmarketplace.cart.dto.AddCartItemRequestDto;
import com.example.autopartsmarketplace.cart.dto.CartResponseDto;
import com.example.autopartsmarketplace.cart.dto.UpdateCartItemQuantityRequestDto;
import com.example.autopartsmarketplace.cart.service.CartService;
import com.example.autopartsmarketplace.constants.ApiPaths;
import com.example.autopartsmarketplace.response.ApiResponse;
import com.example.autopartsmarketplace.user.entity.UserEntity;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping(ApiPaths.cart)
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class CartController {

    private final CartService cartService;

    @GetMapping
    public ApiResponse<CartResponseDto> getCart(
            @AuthenticationPrincipal UserEntity userEntity
    ) {
        return ApiResponse.success(
                cartService.getCart(userEntity),
                "Səbət"
        );
    }

    @PostMapping("/items")
    public ResponseEntity<ApiResponse<CartResponseDto>> addItem(
            @AuthenticationPrincipal UserEntity userEntity,
            @Valid @RequestBody AddCartItemRequestDto requestDto
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success(
                        cartService.addItem(userEntity, requestDto),
                        "Məhsul səbətə əlavə edildi"
                )
        );
    }

    @PatchMapping("/items/{cartItemId}")
    public ApiResponse<CartResponseDto> updateItemQuantity(
            @AuthenticationPrincipal UserEntity userEntity,
            @PathVariable
            @Positive(message = "Səbət elementi id müsbət rəqəm olmalıdır")
            Long cartItemId,
            @Valid @RequestBody
            UpdateCartItemQuantityRequestDto requestDto
    ) {
        return ApiResponse.success(
                cartService.updateItemQuantity(
                        userEntity,
                        cartItemId,
                        requestDto
                ),
                "Səbətdəki miqdar yeniləndi"
        );
    }

    @DeleteMapping("/items/{cartItemId}")
    public ApiResponse<Void> deleteItem(
            @AuthenticationPrincipal UserEntity userEntity,
            @PathVariable
            @Positive(message = "Səbət elementi id müsbət rəqəm olmalıdır")
            Long cartItemId
    ) {
        cartService.deleteItem(userEntity, cartItemId);

        return ApiResponse.success(
                null,
                "Məhsul səbətdən silindi"
        );
    }
}