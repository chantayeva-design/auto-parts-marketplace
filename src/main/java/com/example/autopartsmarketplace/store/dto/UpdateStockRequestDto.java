package com.example.autopartsmarketplace.store.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateStockRequestDto {

    @NotNull(message = "Stok miqdarı daxil edilməlidir")
    @PositiveOrZero(
            message = "Stok miqdarı mənfi ola bilməz"
    )
    private Integer stockQuantity;
}