package com.example.autopartsmarketplace.store.service;

import com.example.autopartsmarketplace.catalog.repository.PartRepository;
import com.example.autopartsmarketplace.exception.BusinessException;
import com.example.autopartsmarketplace.exception.ResourceNotFoundException;
import com.example.autopartsmarketplace.enums.OfferSortType;
import com.example.autopartsmarketplace.store.dto.StoreOfferResponseDto;
import com.example.autopartsmarketplace.store.mapper.StoreOfferMapper;
import com.example.autopartsmarketplace.store.repository.StoreOfferRepository;
import com.example.autopartsmarketplace.util.DistanceUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StoreOfferService {

    private final StoreOfferRepository storeOfferRepository;
    private final PartRepository partRepository;
    private final StoreOfferMapper storeOfferMapper;

    @Transactional(readOnly = true)
    public List<StoreOfferResponseDto> getOffersByPart(
            Long partId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Double userLatitude,
            Double userLongitude,
            OfferSortType sortType
    ) {
        boolean partExists = partRepository.existsById(partId);

        if (!partExists) {
            throw new ResourceNotFoundException(
                    "Ehtiyat hissəsi tapılmadı"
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

        return storeOfferRepository
                .findAllByPartIdAndActiveTrueOrderByPriceAsc(partId)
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

        return Comparator.comparing(StoreOfferResponseDto::getPrice);
    }
}
