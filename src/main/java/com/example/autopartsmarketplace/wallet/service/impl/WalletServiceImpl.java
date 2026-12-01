package com.example.autopartsmarketplace.wallet.service.impl;
import com.example.autopartsmarketplace.enums.WalletTransactionType;
import com.example.autopartsmarketplace.exception.BusinessException;
import com.example.autopartsmarketplace.order.entity.CustomerOrderEntity;
import com.example.autopartsmarketplace.user.entity.UserEntity;
import com.example.autopartsmarketplace.wallet.dto.TopUpWalletRequestDto;
import com.example.autopartsmarketplace.wallet.dto.WalletResponseDto;
import com.example.autopartsmarketplace.wallet.dto.WalletTransactionResponseDto;
import com.example.autopartsmarketplace.wallet.entity.WalletEntity;
import com.example.autopartsmarketplace.wallet.entity.WalletTransactionEntity;
import com.example.autopartsmarketplace.wallet.mapper.WalletMapper;
import com.example.autopartsmarketplace.wallet.repository.WalletRepository;
import com.example.autopartsmarketplace.wallet.repository.WalletTransactionRepository;
import com.example.autopartsmarketplace.wallet.service.WalletService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.List;
@Slf4j
@Service
@RequiredArgsConstructor
public class WalletServiceImpl implements WalletService {

    private final WalletRepository walletRepository;
    private final WalletTransactionRepository transactionRepository;
    private final WalletMapper walletMapper;

    @Override
    @Transactional
    public WalletResponseDto getMyWallet(UserEntity userEntity) {
        return walletMapper.toWalletResponseDto(
                getOrCreateWallet(userEntity)
        );
    }

    @Override
    @Transactional
    public WalletResponseDto topUp(
            UserEntity userEntity,
            TopUpWalletRequestDto requestDto
    ) {
        WalletEntity walletEntity = getOrCreateWallet(userEntity);

        BigDecimal balanceBefore = walletEntity.getBalance();
        BigDecimal balanceAfter = balanceBefore.add(
                requestDto.getAmount()
        );

        walletEntity.setBalance(balanceAfter);
        walletRepository.save(walletEntity);

        saveTransaction(
                walletEntity,
                null,
                WalletTransactionType.TOP_UP,
                requestDto.getAmount(),
                balanceBefore,
                balanceAfter
        );
        log.info(
                "Wallet topped up: userId={}, amount={}, balanceAfter={}",
                userEntity.getId(),
                requestDto.getAmount(),
                balanceAfter
        );

        return walletMapper.toWalletResponseDto(walletEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<WalletTransactionResponseDto> getMyTransactions(
            UserEntity userEntity
    ) {
        return transactionRepository
                .findAllByWalletUserIdOrderByCreatedAtDesc(
                        userEntity.getId()
                )
                .stream()
                .map(walletMapper::toTransactionResponseDto)
                .toList();
    }

    @Override
    @Transactional
    public void chargeForOrder(
            UserEntity userEntity,
            CustomerOrderEntity orderEntity,
            BigDecimal amount
    ) {
        WalletEntity walletEntity = walletRepository
                .findByUserIdForUpdate(userEntity.getId())
                .orElseGet(() -> createWallet(userEntity));

        BigDecimal balanceBefore = walletEntity.getBalance();

        if (balanceBefore.compareTo(amount) < 0) {
            log.warn(
                    "Payment rejected because balance is insufficient: userId={}, orderId={}, balance={}, required={}",
                    userEntity.getId(),
                    orderEntity.getId(),
                    balanceBefore,
                    amount
            );
            throw new BusinessException(
                    "Balans sifarişi ödəmək üçün kifayət deyil"
            );
        }

        BigDecimal balanceAfter = balanceBefore.subtract(amount);

        walletEntity.setBalance(balanceAfter);
        walletRepository.save(walletEntity);

        saveTransaction(
                walletEntity,
                orderEntity,
                WalletTransactionType.PURCHASE,
                amount,
                balanceBefore,
                balanceAfter
        );
        log.info(
                "Wallet charged: userId={}, orderId={}, amount={}, balanceAfter={}",
                userEntity.getId(),
                orderEntity.getId(),
                amount,
                balanceAfter
        );
    }

    private WalletEntity getOrCreateWallet(UserEntity userEntity) {
        return walletRepository
                .findByUserIdAndDeletedFalse(userEntity.getId())
                .orElseGet(() -> createWallet(userEntity));
    }

    private WalletEntity createWallet(UserEntity userEntity) {
        WalletEntity walletEntity = new WalletEntity();
        walletEntity.setUser(userEntity);
        walletEntity.setBalance(BigDecimal.ZERO);

        return walletRepository.save(walletEntity);
    }

    private void saveTransaction(
            WalletEntity walletEntity,
            CustomerOrderEntity orderEntity,
            WalletTransactionType transactionType,
            BigDecimal amount,
            BigDecimal balanceBefore,
            BigDecimal balanceAfter
    ) {
        WalletTransactionEntity transactionEntity =
                new WalletTransactionEntity();

        transactionEntity.setWallet(walletEntity);
        transactionEntity.setOrder(orderEntity);
        transactionEntity.setTransactionType(transactionType);
        transactionEntity.setAmount(amount);
        transactionEntity.setBalanceBefore(balanceBefore);
        transactionEntity.setBalanceAfter(balanceAfter);

        transactionRepository.save(transactionEntity);

    }

    @Override
    @Transactional
    public void refundForOrder(
            UserEntity userEntity,
            CustomerOrderEntity orderEntity,
            BigDecimal amount
    ) {
        WalletEntity walletEntity = walletRepository
                .findByUserIdForUpdate(userEntity.getId())
                .orElseGet(() -> createWallet(userEntity));

        BigDecimal balanceBefore = walletEntity.getBalance();
        BigDecimal balanceAfter = balanceBefore.add(amount);

        walletEntity.setBalance(balanceAfter);
        walletRepository.save(walletEntity);

        saveTransaction(
                walletEntity,
                orderEntity,
                WalletTransactionType.REFUND,
                amount,
                balanceBefore,
                balanceAfter
        );

        log.info(
                "Wallet refunded: userId={}, orderId={}, amount={}, balanceAfter={}",
                userEntity.getId(),
                orderEntity.getId(),
                amount,
                balanceAfter
        );
    }

}
