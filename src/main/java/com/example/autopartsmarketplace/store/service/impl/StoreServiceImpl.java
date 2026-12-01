package com.example.autopartsmarketplace.store.service.impl;

import com.example.autopartsmarketplace.exception.BusinessException;
import com.example.autopartsmarketplace.store.dto.CreateStoreRequestDto;
import com.example.autopartsmarketplace.store.dto.StoreResponseDto;
import com.example.autopartsmarketplace.store.entity.StoreEntity;
import com.example.autopartsmarketplace.store.mapper.StoreMapper;
import com.example.autopartsmarketplace.store.repository.StoreRepository;
import com.example.autopartsmarketplace.store.service.StoreService;
import com.example.autopartsmarketplace.user.entity.UserEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class StoreServiceImpl implements StoreService {

    private final StoreRepository storeRepository;
    private final StoreMapper storeMapper;

    @Override
    @Transactional
    public StoreResponseDto createStore(
            UserEntity sellerEntity,
            CreateStoreRequestDto requestDto
    ) {
        boolean storeExists = storeRepository
                .existsBySellerIdAndNameIgnoreCaseAndDeletedFalse(
                        sellerEntity.getId(),
                        requestDto.getName().trim()
                );

        if (storeExists) {
            throw new BusinessException(
                    "Bu ad ilə mağaza artıq mövcuddur"
            );
        }

        StoreEntity storeEntity = new StoreEntity();
        storeEntity.setSeller(sellerEntity);
        storeEntity.setName(requestDto.getName().trim());
        storeEntity.setAddress(requestDto.getAddress().trim());
        storeEntity.setLatitude(requestDto.getLatitude());
        storeEntity.setLongitude(requestDto.getLongitude());
        storeEntity.setActive(true);
        storeEntity.setDeleted(false);

        StoreEntity savedStore = storeRepository.save(storeEntity);

        log.info(
                "Store created: storeId={}, sellerId={}, name={}",
                savedStore.getId(),
                sellerEntity.getId(),
                savedStore.getName()
        );

        return storeMapper.toResponseDto(savedStore);
    }
}