package com.example.autopartsmarketplace.wallet.mapper;

import com.example.autopartsmarketplace.mapper.GlobalMapperConfig;
import com.example.autopartsmarketplace.wallet.dto.WalletResponseDto;
import com.example.autopartsmarketplace.wallet.dto.WalletTransactionResponseDto;
import com.example.autopartsmarketplace.wallet.entity.WalletEntity;
import com.example.autopartsmarketplace.wallet.entity.WalletTransactionEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = GlobalMapperConfig.class)
public interface WalletMapper {

    @Mapping(source = "id", target = "walletId")
    WalletResponseDto toWalletResponseDto(WalletEntity walletEntity);

    @Mapping(source = "order.id", target = "orderId")
    WalletTransactionResponseDto toTransactionResponseDto(
            WalletTransactionEntity transactionEntity
    );
}
