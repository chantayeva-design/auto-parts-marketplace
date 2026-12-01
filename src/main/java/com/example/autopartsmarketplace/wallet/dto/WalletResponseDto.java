package com.example.autopartsmarketplace.wallet.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class WalletResponseDto {

    private Long walletId;
    private BigDecimal balance;
    private LocalDateTime createdAt;
}