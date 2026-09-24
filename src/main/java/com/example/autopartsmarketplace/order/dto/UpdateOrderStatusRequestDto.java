package com.example.autopartsmarketplace.order.dto;

import com.example.autopartsmarketplace.enums.OrderStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateOrderStatusRequestDto {

    @NotNull(message = "Sifariş statusu daxil edilməlidir")
    private OrderStatus status;
}