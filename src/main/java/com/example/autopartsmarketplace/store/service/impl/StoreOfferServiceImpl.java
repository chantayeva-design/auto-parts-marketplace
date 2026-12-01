package com.example.autopartsmarketplace.store.service.impl;

import com.example.autopartsmarketplace.catalog.entity.PartEntity;
import com.example.autopartsmarketplace.catalog.repository.PartRepository;
import com.example.autopartsmarketplace.enums.OfferSortType;
import com.example.autopartsmarketplace.exception.BusinessException;
import com.example.autopartsmarketplace.exception.ResourceNotFoundException;
import com.example.autopartsmarketplace.response.PageResponseDto;
import com.example.autopartsmarketplace.store.dto.CreateStoreOfferRequestDto;
import com.example.autopartsmarketplace.store.dto.StoreOfferResponseDto;
import com.example.autopartsmarketplace.store.dto.UpdateStockRequestDto;
import com.example.autopartsmarketplace.store.entity.StoreEntity;
import com.example.autopartsmarketplace.store.entity.StoreOfferEntity;
import com.example.autopartsmarketplace.store.mapper.StoreOfferMapper;
import com.example.autopartsmarketplace.store.repository.StoreOfferRepository;
import com.example.autopartsmarketplace.store.repository.StoreRepository;
import com.example.autopartsmarketplace.store.service.StoreOfferService;
import com.example.autopartsmarketplace.user.entity.UserEntity;
import com.example.autopartsmarketplace.util.DistanceUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;


@Slf4j
@Service
@RequiredArgsConstructor
public class StoreOfferServiceImpl implements StoreOfferService {

    private final StoreOfferRepository storeOfferRepository;
    private final PartRepository partRepository;
    private final StoreOfferMapper storeOfferMapper;
    private final StoreRepository storeRepository;

    @Override
    @Transactional(readOnly = true)
    public PageResponseDto<StoreOfferResponseDto> getOffersByPart(
            Long partId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Double userLatitude,
            Double userLongitude,
            OfferSortType sortType,
            int page,
            int size
    ) {
        if (!partRepository.existsById(partId)) {
            throw new ResourceNotFoundException(
                    "Ehtiyat hissəsi tapılmadı"
            );
        }

        validateRequest(
                minPrice,
                maxPrice,
                userLatitude,
                userLongitude,
                sortType
        );

        List<StoreOfferResponseDto> offers = storeOfferRepository
                .findAllByPartIdAndActiveTrueAndDeletedFalseAndStoreActiveTrueAndStoreDeletedFalseOrderByPriceAsc(
                        partId
                )
                .stream()
                .filter(offer -> minPrice == null
                        || offer.getPrice().compareTo(minPrice) >= 0)
                .filter(offer -> maxPrice == null
                        || offer.getPrice().compareTo(maxPrice) <= 0)
                .map(storeOfferMapper::toResponseDto)
                .peek(responseDto -> setDistance(
                        responseDto,
                        userLatitude,
                        userLongitude
                ))
                .sorted(createComparator(sortType))
                .toList();
        log.info(
                "Store offers requested: partId={}, count={}, page={}, size={}, sortType={}",
                partId,
                offers.size(),
                page,
                size,
                sortType
        );

        return createPageResponse(offers, page, size);
    }

    @Override
    @Transactional
    public StoreOfferResponseDto createOffer(
            UserEntity sellerEntity,
            CreateStoreOfferRequestDto requestDto
    ) {
        StoreEntity storeEntity = storeRepository
                .findByIdAndSellerIdAndActiveTrueAndDeletedFalse(
                        requestDto.getStoreId(),
                        sellerEntity.getId()
                )
                .orElseThrow(() -> new BusinessException(
                        "Bu mağaza sizə aid deyil"
                ));

        PartEntity partEntity = partRepository
                .findById(requestDto.getPartId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Ehtiyat hissəsi tapılmadı"
                ));

        boolean offerExists = storeOfferRepository
                .existsByStoreIdAndPartId(
                        storeEntity.getId(),
                        partEntity.getId()
                );

        if (offerExists) {
            throw new BusinessException(
                    "Bu hissə üçün mağaza təklifi artıq mövcuddur"
            );
        }

        StoreOfferEntity storeOfferEntity = new StoreOfferEntity();
        storeOfferEntity.setStore(storeEntity);
        storeOfferEntity.setPart(partEntity);
        storeOfferEntity.setPrice(requestDto.getPrice());
        storeOfferEntity.setStockQuantity(
                requestDto.getStockQuantity()
        );
        storeOfferEntity.setActive(true);
        storeOfferEntity.setDeleted(false);

        StoreOfferEntity savedOffer = storeOfferRepository
                .save(storeOfferEntity);

        log.info(
                "Store offer created: offerId={}, storeId={}, partId={}, sellerId={}",
                savedOffer.getId(),
                storeEntity.getId(),
                partEntity.getId(),
                sellerEntity.getId()
        );

        return storeOfferMapper.toResponseDto(savedOffer);
    }

    @Override
    @Transactional
    public StoreOfferResponseDto updateStock(
            UserEntity sellerEntity,
            Long offerId,
            UpdateStockRequestDto requestDto
    ) {
        StoreOfferEntity storeOfferEntity = storeOfferRepository
                .findByIdAndDeletedFalse(offerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Mağaza təklifi tapılmadı"
                ));

        validateOwner(storeOfferEntity, sellerEntity);

        if (!storeOfferEntity.getActive()) {
            throw new BusinessException(
                    "Bu mağaza təklifi aktiv deyil"
            );
        }

        storeOfferEntity.setStockQuantity(
                requestDto.getStockQuantity()
        );

        StoreOfferEntity savedOffer = storeOfferRepository
                .save(storeOfferEntity);
        log.info(
                "Store offer stock updated: offerId={}, sellerId={}, stockQuantity={}",
                savedOffer.getId(),
                sellerEntity.getId(),
                savedOffer.getStockQuantity()
        );

        return storeOfferMapper.toResponseDto(savedOffer);
    }

    @Override
    @Transactional
    public void deleteOffer(
            UserEntity sellerEntity,
            Long offerId
    ) {
        StoreOfferEntity storeOfferEntity = storeOfferRepository
                .findByIdAndDeletedFalse(offerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Mağaza təklifi tapılmadı"
                ));

        validateOwner(storeOfferEntity, sellerEntity);

        storeOfferEntity.markDeleted();

        storeOfferRepository.save(storeOfferEntity);
        log.info(
                "Store offer soft deleted: offerId={}, sellerId={}",
                offerId,
                sellerEntity.getId()
        );
    }

    private void validateOwner(
            StoreOfferEntity storeOfferEntity,
            UserEntity sellerEntity
    ) {
        boolean isOwner = storeOfferEntity
                .getStore()
                .getSeller()
                .getId()
                .equals(sellerEntity.getId());

        if (!isOwner) {
            throw new BusinessException(
                    "Bu təklifi idarə etmək hüququnuz yoxdur"
            );
        }
    }

    private void validateRequest(
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Double userLatitude,
            Double userLongitude,
            OfferSortType sortType
    ) {
        if (minPrice != null
                && maxPrice != null
                && minPrice.compareTo(maxPrice) > 0) {
            throw new BusinessException(
                    "Minimum qiymət maksimum qiymətdən böyük ola bilməz"
            );
        }

        boolean onlyOneCoordinateExists =
                (userLatitude == null && userLongitude != null)
                        || (userLatitude != null && userLongitude == null);

        if (onlyOneCoordinateExists) {
            throw new BusinessException(
                    "Enlik və uzunluq birlikdə göndərilməlidir"
            );
        }

        if (sortType == OfferSortType.DISTANCE
                && userLatitude == null) {
            throw new BusinessException(
                    "Məsafəyə görə sıralama üçün koordinatlar lazımdır"
            );
        }
    }

    private void setDistance(
            StoreOfferResponseDto responseDto,
            Double userLatitude,
            Double userLongitude
    ) {
        if (userLatitude == null || userLongitude == null) {
            return;
        }

        double distance = DistanceUtil.calculateDistanceKm(
                userLatitude,
                userLongitude,
                responseDto.getStoreLatitude(),
                responseDto.getStoreLongitude()
        );

        responseDto.setDistanceKm(
                Math.round(distance * 100.0) / 100.0
        );
    }

    private Comparator<StoreOfferResponseDto> createComparator(
            OfferSortType sortType
    ) {
        if (sortType == OfferSortType.DISTANCE) {
            return Comparator.comparing(
                    StoreOfferResponseDto::getDistanceKm
            );
        }

        return Comparator.comparing(
                StoreOfferResponseDto::getPrice
        );
    }

    private PageResponseDto<StoreOfferResponseDto> createPageResponse(
            List<StoreOfferResponseDto> offers,
            int page,
            int size
    ) {
        int totalElements = offers.size();
        long offset = (long) page * size;

        int fromIndex = (int) Math.min(offset, totalElements);
        int toIndex = Math.min(fromIndex + size, totalElements);

        int totalPages = (int) Math.ceil(
                (double) totalElements / size
        );

        return new PageResponseDto<>(
                List.copyOf(offers.subList(fromIndex, toIndex)),
                page,
                size,
                totalElements,
                totalPages,
                toIndex < totalElements
        );
    }
}