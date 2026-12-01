package com.example.autopartsmarketplace.catalog.service.impl;

import com.example.autopartsmarketplace.catalog.dto.CarBrandResponseDto;
import com.example.autopartsmarketplace.catalog.dto.CarModelResponseDto;
import com.example.autopartsmarketplace.catalog.mapper.CarMapper;
import com.example.autopartsmarketplace.catalog.repository.CarBrandRepository;
import com.example.autopartsmarketplace.catalog.repository.CarModelRepository;
import com.example.autopartsmarketplace.catalog.service.CarCatalogService;
import com.example.autopartsmarketplace.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CarCatalogServiceImpl implements CarCatalogService {

    private final CarBrandRepository carBrandRepository;
    private final CarModelRepository carModelRepository;
    private final CarMapper carMapper;

    @Override
    @Transactional(readOnly = true)
    public List<CarBrandResponseDto> getAllBrands() {
        List<CarBrandResponseDto> brands = carBrandRepository
                .findAllByActiveTrueAndDeletedFalseOrderByNameAsc()
                .stream()
                .map(carMapper::toBrandResponseDto)
                .toList();

        log.info("Car brands requested: count={}", brands.size());

        return brands;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CarModelResponseDto> getModelsByBrandId(
            Long brandId
    ) {
        boolean brandExists = carBrandRepository.existsByIdAndActiveTrueAndDeletedFalse(brandId);

        if (!brandExists) {
            throw new ResourceNotFoundException("Marka tapılmadı");
        }

        List<CarModelResponseDto> models = carModelRepository
                .findByBrandIdAndActiveTrueAndDeletedFalseAndBrandActiveTrueAndBrandDeletedFalseOrderByNameAsc(
                        brandId
                )
                .stream()
                .map(carMapper::toModelResponseDto)
                .toList();

        log.info(
                "Car models requested: brandId={}, count={}",
                brandId,
                models.size()
        );

        return models;
    }
}