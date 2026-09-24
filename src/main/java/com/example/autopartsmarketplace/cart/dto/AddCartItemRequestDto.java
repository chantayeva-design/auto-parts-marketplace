package com.example.autopartsmarketplace.cart.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AddCartItemRequestDto {

    @NotNull(message = "Təklif id daxil edilməlidir")
    @Positive(message = "Təklif id müsbət rəqəm olmalıdır")
    private Long storeOfferId;

    @NotNull(message = "Miqdar daxil edilməlidir")
    @Min(value = 1, message = "Miqdar ən azı 1 olmalıdır")
    @Max(value = 99, message = "Miqdar maksimum 99 ola bilər")
    private Integer quantity;
}
