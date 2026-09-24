package com.example.autopartsmarketplace.store.controller;

import com.example.autopartsmarketplace.constants.ApiPaths;
import com.example.autopartsmarketplace.response.ApiResponse;
import com.example.autopartsmarketplace.enums.OfferSortType;
import com.example.autopartsmarketplace.store.dto.StoreOfferResponseDto;
import com.example.autopartsmarketplace.store.service.StoreOfferService;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping(ApiPaths.offers)
@RequiredArgsConstructor
@Validated
public class StoreOfferController {

    private final StoreOfferService storeOfferService;

    @GetMapping
    public ApiResponse<List<StoreOfferResponseDto>> getOffersByPart(
            @RequestParam
            @Positive(message = "Hissə id müsbət rəqəm olmalıdır")
            Long partId,

            @RequestParam(required = false)
            @DecimalMin(
                    value = "0.01",
                    message = "Minimum qiymət 0.01-dən az ola bilməz"
            )
            BigDecimal minPrice,

            @RequestParam(required = false)
            @DecimalMin(
                    value = "0.01",
                    message = "Maksimum qiymət 0.01-dən az ola bilməz"
            )
            BigDecimal maxPrice,

            @RequestParam(required = false)
            @DecimalMin("-90")
            @DecimalMax("90")
            Double userLatitude,

            @RequestParam(required = false)
            @DecimalMin("-180")
            @DecimalMax("180")
            Double userLongitude,

            @RequestParam(defaultValue = "PRICE")
            OfferSortType sortType
    ) {
        List<StoreOfferResponseDto> responseDtos =
                storeOfferService.getOffersByPart(
                        partId,
                        minPrice,
                        maxPrice,
                        userLatitude,
                        userLongitude,
                        sortType
                );

        return ApiResponse.success(
                responseDtos,
                "Mağazalardakı qiymət təklifləri"
        );
    }
}
