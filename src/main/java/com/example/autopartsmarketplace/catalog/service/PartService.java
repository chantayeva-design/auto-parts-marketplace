package com.example.autopartsmarketplace.catalog.service;

import com.example.autopartsmarketplace.catalog.dto.PartResponseDto;
import com.example.autopartsmarketplace.catalog.entity.PartEntity;
import com.example.autopartsmarketplace.catalog.mapper.PartMapper;
import com.example.autopartsmarketplace.catalog.repository.CarModelRepository;
import com.example.autopartsmarketplace.catalog.repository.PartRepository;
import com.example.autopartsmarketplace.exception.ResourceNotFoundException;
import com.example.autopartsmarketplace.enums.PartCategory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PartService {

    private final PartRepository partRepository;
    private final CarModelRepository carModelRepository;
    private final PartMapper partMapper;

    @Transactional(readOnly = true)
    public List<PartResponseDto> getPartsByCarModel(
            Long carModelId,
            PartCategory category
    ) {
        boolean modelExists = carModelRepository.existsById(carModelId);

        if (!modelExists) {
            throw new ResourceNotFoundException(
                    "Avtomobil modeli tapılmadı"
            );
        }

        List<PartEntity> parts;

        if (category == null) {
            parts = partRepository
                    .findDistinctByCompatibleModelsIdAndActiveTrue(
                            carModelId
                    );
        } else {
            parts = partRepository
                    .findDistinctByCompatibleModelsIdAndCategoryAndActiveTrue(
                            carModelId,
                            category
                    );
        }

        return parts.stream()
                .map(partMapper::toResponseDto)
                .toList();
    }

    public PartCategory[] getAllCategories() {
        return PartCategory.values();
    }
}
