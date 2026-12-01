package com.example.autopartsmarketplace.address.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateUserAddressRequestDto {

    @NotBlank(message = "Ünvan adı daxil edilməlidir")
    @Size(max = 100)
    private String title;

    @NotBlank(message = "Şəhər daxil edilməlidir")
    @Size(max = 100)
    private String city;

    @NotBlank(message = "Ünvan daxil edilməlidir")
    @Size(max = 300)
    private String addressLine;

    private Double latitude;
    private Double longitude;
    private Boolean defaultAddress;
}
