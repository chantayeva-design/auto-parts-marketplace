package com.example.autopartsmarketplace.catalog.service.impl;

import com.example.autopartsmarketplace.catalog.dto.CarModelResponseDto;
import com.example.autopartsmarketplace.catalog.dto.CreateCarModelRequestDto;
import com.example.autopartsmarketplace.catalog.dto.CreatePartRequestDto;
import com.example.autopartsmarketplace.catalog.dto.PartResponseDto;
import com.example.autopartsmarketplace.catalog.entity.CarBrandEntity;
import com.example.autopartsmarketplace.catalog.entity.CarModelEntity;
import com.example.autopartsmarketplace.catalog.entity.PartEntity;
import com.example.autopartsmarketplace.catalog.mapper.CarMapper;
import com.example.autopartsmarketplace.catalog.mapper.PartMapper;
import com.example.autopartsmarketplace.catalog.repository.CarBrandRepository;
import com.example.autopartsmarketplace.catalog.repository.CarModelRepository;
import com.example.autopartsmarketplace.catalog.repository.PartRepository;
import com.example.autopartsmarketplace.catalog.service.AdminCatalogService;
import com.example.autopartsmarketplace.exception.BusinessException;
import com.example.autopartsmarketplace.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminCatalogServiceImpl implements AdminCatalogService {

    private final CarBrandRepository carBrandRepository;
    private final CarModelRepository carModelRepository;
    private final PartRepository partRepository;
    private final CarMapper carMapper;
    private final PartMapper partMapper;

    @Override
    @Transactional
    public CarModelResponseDto createCarModel(
            CreateCarModelRequestDto requestDto
    ) {
        CarBrandEntity brandEntity = carBrandRepository
                .findByIdAndActiveTrueAndDeletedFalse(
                        requestDto.getBrandId()
                )
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Marka tapılmadı"
                ));

        String modelName = requestDto.getName().trim();

        boolean modelExists = carModelRepository
                .existsByBrandIdAndNameIgnoreCaseAndDeletedFalse(
                        brandEntity.getId(),
                        modelName
                );

        if (modelExists) {
            throw new BusinessException(
                    "Bu model seçilmiş marka üçün artıq mövcuddur"
            );
        }

        CarModelEntity carModelEntity = new CarModelEntity();
        carModelEntity.setBrand(brandEntity);
        carModelEntity.setName(modelName);
        carModelEntity.setActive(true);
        carModelEntity.setDeleted(false);

        CarModelEntity savedModel = carModelRepository
                .save(carModelEntity);

        log.info(
                "Car model created: modelId={}, brandId={}, name={}",
                savedModel.getId(),
                brandEntity.getId(),
                savedModel.getName()
        );

        return carMapper.toModelResponseDto(savedModel);
    }

    @Override
    @Transactional
    public PartResponseDto createPart(
            CreatePartRequestDto requestDto
    ) {
        String article = requestDto.getArticle()
                .trim()
                .toUpperCase(Locale.ROOT);

        boolean partExists = partRepository
                .existsByArticleIgnoreCaseAndDeletedFalse(article);

        if (partExists) {
            throw new BusinessException(
                    "Bu məqalə kodu ilə hissə artıq mövcuddur"
            );
        }

        List<CarModelEntity> modelEntities = carModelRepository
                .findAllByIdInAndActiveTrueAndDeletedFalse(
                        requestDto.getCompatibleModelIds()
                );

        if (modelEntities.size()
                != requestDto.getCompatibleModelIds().size()) {
            throw new BusinessException(
                    "Seçilmiş modellərdən biri tapılmadı və ya aktiv deyil"
            );
        }

        PartEntity partEntity = new PartEntity();
        partEntity.setArticle(article);
        partEntity.setName(requestDto.getName().trim());
        partEntity.setManufacturer(
                requestDto.getManufacturer().trim()
        );
        partEntity.setCategory(requestDto.getCategory());
        partEntity.setDescription(
                requestDto.getDescription() == null
                        ? null
                        : requestDto.getDescription().trim()
        );
        partEntity.setCompatibleModels(
                new HashSet<>(modelEntities)
        );
        partEntity.setActive(true);
        partEntity.setDeleted(false);

        PartEntity savedPart = partRepository.save(partEntity);

        log.info(
                "Part created: partId={}, article={}, modelsCount={}",
                savedPart.getId(),
                savedPart.getArticle(),
                modelEntities.size()
        );

        return partMapper.toResponseDto(savedPart);
    }
}