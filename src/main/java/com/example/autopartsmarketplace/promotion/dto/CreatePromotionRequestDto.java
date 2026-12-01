package com.example.autopartsmarketplace.promotion.dto;

import com.example.autopartsmarketplace.enums.PromotionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class CreatePromotionRequestDto {

    @NotBlank(message = "Promo kod daxil edilməlidir")
    @Size(max = 50)
    private String code;

    @NotNull(message = "Endirim növü daxil edilməlidir")
    private PromotionType promotionType;

    @NotNull(message = "Endirim məbləği daxil edilməlidir")
    @DecimalMin(
            value = "0.01",
            message = "Endirim məbləği 0.01-dən az ola bilməz"
    )
    private BigDecimal discountValue;

    @NotNull(message = "Minimum sifariş məbləği daxil edilməlidir")
    @DecimalMin(
            value = "0.00",
            message = "Minimum sifariş məbləği mənfi ola bilməz"
    )
    private BigDecimal minimumOrderAmount;

    @NotNull(message = "Başlanğıc tarixi daxil edilməlidir")
    private LocalDateTime startsAt;

    @NotNull(message = "Bitmə tarixi daxil edilməlidir")
    private LocalDateTime endsAt;

    @Positive(message = "İstifadə limiti müsbət rəqəm olmalıdır")
    private Integer usageLimit;
}