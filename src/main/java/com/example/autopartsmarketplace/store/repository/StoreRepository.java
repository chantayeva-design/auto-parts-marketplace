package com.example.autopartsmarketplace.store.repository;


import com.example.autopartsmarketplace.store.entity.StoreEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StoreRepository extends JpaRepository<StoreEntity, Long> {

    List<StoreEntity> findAllByActiveTrueAndDeletedFalse();

    Optional<StoreEntity>
    findByIdAndSellerIdAndActiveTrueAndDeletedFalse(
            Long storeId,
            Long sellerId
    );
    boolean existsBySellerIdAndNameIgnoreCaseAndDeletedFalse(
            Long sellerId,
            String name
    );
}
