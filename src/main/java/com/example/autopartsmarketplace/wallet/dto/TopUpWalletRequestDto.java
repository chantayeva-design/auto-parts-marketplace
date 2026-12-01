package com.example.autopartsmarketplace.wallet.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class TopUpWalletRequestDto {

    @NotNull(message = "Məbləğ daxil edilməlidir")
    @DecimalMin(
            value = "0.01",
            message = "Məbləğ 0.01-dən az ola bilməz"
    )
    private BigDecimal amount;
}