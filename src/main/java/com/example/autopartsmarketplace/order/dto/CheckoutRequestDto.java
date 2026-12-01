package com.example.autopartsmarketplace.order.dto;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CheckoutRequestDto {

    @Positive(message = "Ünvan id müsbət rəqəm olmalıdır")
    private Long addressId;

    @Size(max = 50)
    private String promoCode;
}
