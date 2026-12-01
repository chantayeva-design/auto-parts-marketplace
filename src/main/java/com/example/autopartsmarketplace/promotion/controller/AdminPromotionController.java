package com.example.autopartsmarketplace.promotion.controller;

import com.example.autopartsmarketplace.constants.ApiPaths;
import com.example.autopartsmarketplace.promotion.dto.CreatePromotionRequestDto;
import com.example.autopartsmarketplace.promotion.dto.PromotionResponseDto;
import com.example.autopartsmarketplace.promotion.service.PromotionService;
import com.example.autopartsmarketplace.response.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.admin + "/promotions")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@SecurityRequirement(name = "bearerAuth")
public class AdminPromotionController {

    private final PromotionService promotionService;

    @PostMapping
    public ResponseEntity<ApiResponse<PromotionResponseDto>>
    createPromotion(
            @Valid @RequestBody
            CreatePromotionRequestDto requestDto
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success(
                        promotionService.createPromotion(requestDto),
                        "Promo kod uğurla yaradıldı"
                )
        );
    }
}