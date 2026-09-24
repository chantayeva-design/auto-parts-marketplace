package com.example.autopartsmarketplace.catalog.service;

import com.example.autopartsmarketplace.catalog.dto.CarBrandResponseDto;
import com.example.autopartsmarketplace.catalog.dto.CarModelResponseDto;
import com.example.autopartsmarketplace.catalog.mapper.CarMapper;
import com.example.autopartsmarketplace.catalog.repository.CarBrandRepository;
import com.example.autopartsmarketplace.catalog.repository.CarModelRepository;
import com.example.autopartsmarketplace.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CarCatalogService {

    private final CarBrandRepository carBrandRepository;
    private final CarModelRepository carModelRepository;
    private final CarMapper carMapper;

    @Transactional(readOnly = true)
    public List<CarBrandResponseDto> getAllBrands() {
        return carBrandRepository
                .findAllByActiveTrueOrderByNameAsc()
                .stream()
                .map(carMapper::toBrandResponseDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CarModelResponseDto> getModelsByBrandId(
            Long brandId
    ) {
        boolean brandExists = carBrandRepository.existsById(brandId);

        if (!brandExists) {
            throw new ResourceNotFoundException("Marka tapılmadı");
        }

        return carModelRepository
                .findByBrandIdAndActiveTrueOrderByNameAsc(brandId)
                .stream()
                .map(carMapper::toModelResponseDto)
                .toList();
    }
}
