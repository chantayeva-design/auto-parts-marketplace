package com.example.autopartsmarketplace.wallet.service;

import com.example.autopartsmarketplace.order.entity.CustomerOrderEntity;
import com.example.autopartsmarketplace.user.entity.UserEntity;
import com.example.autopartsmarketplace.wallet.dto.TopUpWalletRequestDto;
import com.example.autopartsmarketplace.wallet.dto.WalletResponseDto;
import com.example.autopartsmarketplace.wallet.dto.WalletTransactionResponseDto;

import java.math.BigDecimal;
import java.util.List;

public interface WalletService {

    WalletResponseDto getMyWallet(UserEntity userEntity);

    WalletResponseDto topUp(
            UserEntity userEntity,
            TopUpWalletRequestDto requestDto
    );

    List<WalletTransactionResponseDto> getMyTransactions(
            UserEntity userEntity
    );

    void chargeForOrder(
            UserEntity userEntity,
            CustomerOrderEntity orderEntity,
            BigDecimal amount
    );

    void refundForOrder(
            UserEntity userEntity,
            CustomerOrderEntity orderEntity,
            BigDecimal amount
    );
}
