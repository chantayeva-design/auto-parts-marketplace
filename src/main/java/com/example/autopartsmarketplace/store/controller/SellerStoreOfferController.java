package com.example.autopartsmarketplace.store.controller;

import com.example.autopartsmarketplace.constants.ApiPaths;
import com.example.autopartsmarketplace.response.ApiResponse;
import com.example.autopartsmarketplace.store.dto.CreateStoreOfferRequestDto;
import com.example.autopartsmarketplace.store.dto.StoreOfferResponseDto;
import com.example.autopartsmarketplace.store.dto.UpdateStockRequestDto;
import com.example.autopartsmarketplace.store.service.StoreOfferService;
import com.example.autopartsmarketplace.user.entity.UserEntity;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.DeleteMapping;

@RestController
@RequestMapping(ApiPaths.seller + "/offers")
@RequiredArgsConstructor
@PreAuthorize("hasRole('SELLER')")
@SecurityRequirement(name = "bearerAuth")
public class SellerStoreOfferController {

    private final StoreOfferService storeOfferService;

    @PostMapping
    public ResponseEntity<ApiResponse<StoreOfferResponseDto>> createOffer(
            @AuthenticationPrincipal UserEntity sellerEntity,
            @Valid @RequestBody
            CreateStoreOfferRequestDto requestDto
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success(
                        storeOfferService.createOffer(
                                sellerEntity,
                                requestDto
                        ),
                        "Mağaza təklifi uğurla əlavə edildi"
                )
        );
    }

    @PatchMapping("/{offerId}/stock")
    public ApiResponse<StoreOfferResponseDto> updateStock(
            @AuthenticationPrincipal UserEntity sellerEntity,
            @PathVariable
            @Positive(message = "Təklif id müsbət rəqəm olmalıdır")
            Long offerId,
            @Valid @RequestBody
            UpdateStockRequestDto requestDto
    ) {
        return ApiResponse.success(
                storeOfferService.updateStock(
                        sellerEntity,
                        offerId,
                        requestDto
                ),
                "Stok miqdarı yeniləndi"
        );
    }
    @DeleteMapping("/{offerId}")
    public ApiResponse<Void> deleteOffer(
            @AuthenticationPrincipal UserEntity sellerEntity,
            @PathVariable
            @Positive(message = "Təklif id müsbət rəqəm olmalıdır")
            Long offerId
    ) {
        storeOfferService.deleteOffer(sellerEntity, offerId);

        return ApiResponse.success(
                null,
                "Mağaza təklifi silindi"
        );
    }
}