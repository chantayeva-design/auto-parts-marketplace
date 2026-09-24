package com.example.autopartsmarketplace.store.repository;

import com.example.autopartsmarketplace.store.entity.StoreOfferEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StoreOfferRepository
        extends JpaRepository<StoreOfferEntity, Long> {

    List<StoreOfferEntity> findAllByPartIdAndActiveTrueOrderByPriceAsc(
            Long partId
    );
}
