package com.example.autopartsmarketplace.store.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateStoreRequestDto {

    @NotBlank(message = "Mağaza adı daxil edilməlidir")
    @Size(max = 150)
    private String name;

    @NotBlank(message = "Mağaza ünvanı daxil edilməlidir")
    @Size(max = 300)
    private String address;

    @NotNull(message = "Enlik daxil edilməlidir")
    @DecimalMin(value = "-90")
    @DecimalMax(value = "90")
    private Double latitude;

    @NotNull(message = "Uzunluq daxil edilməlidir")
    @DecimalMin(value = "-180")
    @DecimalMax(value = "180")
    private Double longitude;
}