package com.example.autopartsmarketplace.address.controller;

import com.example.autopartsmarketplace.address.dto.CreateUserAddressRequestDto;
import com.example.autopartsmarketplace.address.dto.UserAddressResponseDto;
import com.example.autopartsmarketplace.address.service.UserAddressService;
import com.example.autopartsmarketplace.constants.ApiPaths;
import com.example.autopartsmarketplace.response.ApiResponse;
import com.example.autopartsmarketplace.user.entity.UserEntity;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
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

import java.util.List;

@RestController
@RequestMapping(ApiPaths.addresses)
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class UserAddressController {

    private final UserAddressService addressService;

    @PostMapping
    public ResponseEntity<ApiResponse<UserAddressResponseDto>>
    createAddress(
            @AuthenticationPrincipal UserEntity userEntity,
            @Valid @RequestBody CreateUserAddressRequestDto requestDto
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success(
                        addressService.createAddress(
                                userEntity,
                                requestDto
                        ),
                        "Ünvan uğurla əlavə edildi"
                )
        );
    }

    @GetMapping
    public ApiResponse<List<UserAddressResponseDto>> getMyAddresses(
            @AuthenticationPrincipal UserEntity userEntity
    ) {
        return ApiResponse.success(
                addressService.getMyAddresses(userEntity),
                "Ünvanlarım"
        );
    }

    @PatchMapping("/{addressId}/default")
    public ApiResponse<UserAddressResponseDto> setDefaultAddress(
            @AuthenticationPrincipal UserEntity userEntity,
            @PathVariable
            @Positive(message = "Ünvan id müsbət rəqəm olmalıdır")
            Long addressId
    ) {
        return ApiResponse.success(
                addressService.setDefaultAddress(
                        userEntity,
                        addressId
                ),
                "Əsas ünvan yeniləndi"
        );
    }

    @DeleteMapping("/{addressId}")
    public ApiResponse<Void> deleteAddress(
            @AuthenticationPrincipal UserEntity userEntity,
            @PathVariable
            @Positive(message = "Ünvan id müsbət rəqəm olmalıdır")
            Long addressId
    ) {
        addressService.deleteAddress(userEntity, addressId);

        return ApiResponse.success(
                null,
                "Ünvan silindi"
        );
    }
}
