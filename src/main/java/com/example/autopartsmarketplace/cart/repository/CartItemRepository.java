package com.example.autopartsmarketplace.cart.repository;

import com.example.autopartsmarketplace.cart.entity.CartItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository
        extends JpaRepository<CartItemEntity, Long> {

    List<CartItemEntity> findAllByUserIdAndDeletedFalse(
            Long userId
    );

    Optional<CartItemEntity> findByUserIdAndStoreOfferId(
            Long userId,
            Long storeOfferId
    );

    Optional<CartItemEntity> findByIdAndUserIdAndDeletedFalse(
            Long id,
            Long userId
    );
}
