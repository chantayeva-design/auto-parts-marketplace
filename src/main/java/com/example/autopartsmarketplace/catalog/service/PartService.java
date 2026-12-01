package com.example.autopartsmarketplace.catalog.service;

import com.example.autopartsmarketplace.catalog.dto.PartResponseDto;
import com.example.autopartsmarketplace.enums.PartCategory;
import com.example.autopartsmarketplace.response.PageResponseDto;

public interface PartService {

    PageResponseDto<PartResponseDto> getPartsByCarModel(
            Long carModelId,
            PartCategory category,
            int page,
            int size
    );

    PartCategory[] getAllCategories();
}
