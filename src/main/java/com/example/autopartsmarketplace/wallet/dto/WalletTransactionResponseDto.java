package com.example.autopartsmarketplace.wallet.dto;
import com.example.autopartsmarketplace.enums.WalletTransactionType;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class WalletTransactionResponseDto {

    private Long id;
    private Long orderId;
    private WalletTransactionType transactionType;
    private BigDecimal amount;
    private BigDecimal balanceBefore;
    private BigDecimal balanceAfter;
    private LocalDateTime createdAt;
}