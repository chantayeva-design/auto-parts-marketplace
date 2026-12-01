package com.example.autopartsmarketplace.wallet.repository;


import com.example.autopartsmarketplace.wallet.entity.WalletTransactionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WalletTransactionRepository
        extends JpaRepository<WalletTransactionEntity, Long> {

    List<WalletTransactionEntity> findAllByWalletUserIdOrderByCreatedAtDesc(
            Long userId
    );
}
