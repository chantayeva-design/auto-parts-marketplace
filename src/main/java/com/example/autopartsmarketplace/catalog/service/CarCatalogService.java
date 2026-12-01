package com.example.autopartsmarketplace.catalog.service;

import com.example.autopartsmarketplace.catalog.dto.CarBrandResponseDto;
import com.example.autopartsmarketplace.catalog.dto.CarModelResponseDto;

import java.util.List;

public interface CarCatalogService {

    List<CarBrandResponseDto> getAllBrands();

    List<CarModelResponseDto> getModelsByBrandId(
            Long brandId
    );
}
