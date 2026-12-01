package com.example.autopartsmarketplace.store.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class CreateStoreOfferRequestDto {

    @NotNull(message = "Mağaza id daxil edilməlidir")
    @Positive(message = "Mağaza id müsbət rəqəm olmalıdır")
    private Long storeId;

    @NotNull(message = "Hissə id daxil edilməlidir")
    @Positive(message = "Hissə id müsbət rəqəm olmalıdır")
    private Long partId;

    @NotNull(message = "Qiymət daxil edilməlidir")
    @DecimalMin(
            value = "0.01",
            message = "Qiymət 0.01-dən az ola bilməz"
    )
    private BigDecimal price;

    @NotNull(message = "Stok miqdarı daxil edilməlidir")
    @PositiveOrZero(
            message = "Stok miqdarı mənfi ola bilməz"
    )
    private Integer stockQuantity;
}
