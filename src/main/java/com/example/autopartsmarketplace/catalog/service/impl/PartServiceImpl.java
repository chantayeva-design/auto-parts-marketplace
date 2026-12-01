package com.example.autopartsmarketplace.catalog.service.impl;

import com.example.autopartsmarketplace.catalog.dto.PartResponseDto;
import com.example.autopartsmarketplace.catalog.entity.PartEntity;
import com.example.autopartsmarketplace.catalog.mapper.PartMapper;
import com.example.autopartsmarketplace.catalog.repository.CarModelRepository;
import com.example.autopartsmarketplace.catalog.repository.PartRepository;
import com.example.autopartsmarketplace.catalog.service.PartService;
import com.example.autopartsmarketplace.enums.PartCategory;
import com.example.autopartsmarketplace.exception.ResourceNotFoundException;
import com.example.autopartsmarketplace.response.PageResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PartServiceImpl implements PartService {

    private final PartRepository partRepository;
    private final CarModelRepository carModelRepository;
    private final PartMapper partMapper;

    @Override
    @Transactional(readOnly = true)
    public PageResponseDto<PartResponseDto> getPartsByCarModel(
            Long carModelId,
            PartCategory category,
            int page,
            int size
    ) {
        boolean modelExists = carModelRepository
                .existsByIdAndActiveTrueAndDeletedFalse(carModelId);;

        if (!modelExists) {
            throw new ResourceNotFoundException(
                    "Avtomobil modeli tapılmadı"
            );
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.ASC, "name")
        );

        Page<PartEntity> partsPage;

        if (category == null) {
            partsPage = partRepository
                    .findDistinctByCompatibleModelsIdAndActiveTrueAndDeletedFalse(
                            carModelId,
                            pageable
                    );
        } else {
            partsPage = partRepository
                    .findDistinctByCompatibleModelsIdAndCategoryAndActiveTrueAndDeletedFalse(
                            carModelId,
                            category,
                            pageable
                    );
        }

        return new PageResponseDto<>(
                partsPage.getContent()
                        .stream()
                        .map(partMapper::toResponseDto)
                        .toList(),
                partsPage.getNumber(),
                partsPage.getSize(),
                partsPage.getTotalElements(),
                partsPage.getTotalPages(),
                partsPage.hasNext()
        );
    }

    @Override
    public PartCategory[] getAllCategories() {
        return PartCategory.values();
    }
}
