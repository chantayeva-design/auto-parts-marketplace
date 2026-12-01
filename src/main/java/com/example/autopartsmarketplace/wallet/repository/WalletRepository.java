package com.example.autopartsmarketplace.wallet.repository;


import com.example.autopartsmarketplace.wallet.entity.WalletEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface WalletRepository
        extends JpaRepository<WalletEntity, Long> {

    Optional<WalletEntity> findByUserIdAndDeletedFalse(
            Long userId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select wallet
            from WalletEntity wallet
            where wallet.user.id = :userId
              and wallet.deleted = false
            """)
    Optional<WalletEntity> findByUserIdForUpdate(
            @Param("userId") Long userId
    );
}