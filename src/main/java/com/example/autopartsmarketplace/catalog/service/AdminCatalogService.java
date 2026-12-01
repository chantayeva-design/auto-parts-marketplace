package com.example.autopartsmarketplace.catalog.service;

import com.example.autopartsmarketplace.catalog.dto.CarModelResponseDto;
import com.example.autopartsmarketplace.catalog.dto.CreateCarModelRequestDto;
import com.example.autopartsmarketplace.catalog.dto.CreatePartRequestDto;
import com.example.autopartsmarketplace.catalog.dto.PartResponseDto;

public interface AdminCatalogService {

    CarModelResponseDto createCarModel(
            CreateCarModelRequestDto requestDto
    );

    PartResponseDto createPart(
            CreatePartRequestDto requestDto
    );
}