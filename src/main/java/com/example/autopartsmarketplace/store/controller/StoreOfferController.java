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
import com.example.autopartsmarketplace.response.PageResponseDto;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import java.math.BigDecimal;

@RestController
@RequestMapping(ApiPaths.offers)
@RequiredArgsConstructor
@Validated
public class StoreOfferController {

    private final StoreOfferService storeOfferService;

    @GetMapping
    public ApiResponse<PageResponseDto<StoreOfferResponseDto>> getOffersByPart(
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
            OfferSortType sortType,

            @RequestParam(defaultValue = "0")
            @Min(value = 0, message = "Səhifə nömrəsi mənfi ola bilməz")
            int page,

            @RequestParam(defaultValue = "10")
            @Min(value = 1, message = "Səhifə ölçüsü ən azı 1 olmalıdır")
            @Max(value = 100, message = "Səhifə ölçüsü ən çox 100 ola bilər")
            int size
    ) {
        PageResponseDto<StoreOfferResponseDto> responseDto =
                storeOfferService.getOffersByPart(
                        partId,
                        minPrice,
                        maxPrice,
                        userLatitude,
                        userLongitude,
                        sortType,
                        page,
                        size
                );

        return ApiResponse.success(
                responseDto,
                "Mağazalardakı qiymət təklifləri"
        );
    }
}
