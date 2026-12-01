package com.example.autopartsmarketplace.catalog.controller;

import com.example.autopartsmarketplace.catalog.dto.CarBrandResponseDto;
import com.example.autopartsmarketplace.catalog.dto.CarModelResponseDto;
import com.example.autopartsmarketplace.catalog.service.CarCatalogService;
import com.example.autopartsmarketplace.catalog.service.PartService;
import com.example.autopartsmarketplace.constants.ApiPaths;
import com.example.autopartsmarketplace.response.ApiResponse;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.example.autopartsmarketplace.catalog.dto.PartResponseDto;
import com.example.autopartsmarketplace.enums.PartCategory;
import org.springframework.web.bind.annotation.RequestParam;
import com.example.autopartsmarketplace.response.PageResponseDto;
import org.springframework.validation.annotation.Validated;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;


import java.util.List;

@RestController
@RequestMapping(ApiPaths.catalog)
@RequiredArgsConstructor
@Validated
public class CarCatalogController {

    private final CarCatalogService carCatalogService;
    private final PartService partService;

    @GetMapping("/brands")
    public ApiResponse<List<CarBrandResponseDto>> getAllBrands() {
        List<CarBrandResponseDto> responseDtos =
                carCatalogService.getAllBrands();

        return ApiResponse.success(responseDtos, "Avtomobil markaları");
    }

    @GetMapping("/brands/{brandId}/models")
    public ApiResponse<List<CarModelResponseDto>> getModelsByBrandId(
            @PathVariable
            @Positive(message = "Marka id müsbət rəqəm olmalıdır")
            Long brandId
    ) {
        List<CarModelResponseDto> responseDtos =
                carCatalogService.getModelsByBrandId(brandId);

        return ApiResponse.success(responseDtos, "Avtomobil modelləri");
    }

    @GetMapping("/part-categories")
    public ApiResponse<PartCategory[]> getAllPartCategories() {
        return ApiResponse.success(
                partService.getAllCategories(),
                "Ehtiyat hissəsi kateqoriyaları"
        );
    }

    @GetMapping("/parts")
    public ApiResponse<PageResponseDto<PartResponseDto>> getPartsByCarModel(
            @RequestParam
            @Positive(message = "Model id müsbət rəqəm olmalıdır")
            Long carModelId,

            @RequestParam(required = false)
            PartCategory category,

            @RequestParam(defaultValue = "0")
            @Min(value = 0, message = "Səhifə nömrəsi mənfi ola bilməz")
            int page,

            @RequestParam(defaultValue = "10")
            @Min(value = 1, message = "Səhifə ölçüsü ən azı 1 olmalıdır")
            @Max(value = 100, message = "Səhifə ölçüsü ən çox 100 ola bilər")
            int size
    ) {
        PageResponseDto<PartResponseDto> responseDto =
                partService.getPartsByCarModel(
                        carModelId,
                        category,
                        page,
                        size
                );

        return ApiResponse.success(
                responseDto,
                "Ehtiyat hissələri"
        );
    }
}
