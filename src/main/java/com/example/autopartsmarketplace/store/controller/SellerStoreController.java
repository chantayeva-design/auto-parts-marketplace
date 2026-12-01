package com.example.autopartsmarketplace.store.controller;

import com.example.autopartsmarketplace.constants.ApiPaths;
import com.example.autopartsmarketplace.response.ApiResponse;
import com.example.autopartsmarketplace.store.dto.CreateStoreRequestDto;
import com.example.autopartsmarketplace.store.dto.StoreResponseDto;
import com.example.autopartsmarketplace.store.service.StoreService;
import com.example.autopartsmarketplace.user.entity.UserEntity;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.seller + "/stores")
@RequiredArgsConstructor
@PreAuthorize("hasRole('SELLER')")
@SecurityRequirement(name = "bearerAuth")
public class SellerStoreController {

    private final StoreService storeService;

    @PostMapping
    public ResponseEntity<ApiResponse<StoreResponseDto>> createStore(
            @AuthenticationPrincipal UserEntity sellerEntity,
            @Valid @RequestBody
            CreateStoreRequestDto requestDto
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success(
                        storeService.createStore(
                                sellerEntity,
                                requestDto
                        ),
                        "Mağaza uğurla yaradıldı"
                )
        );
    }
}