package com.example.autopartsmarketplace.catalog.dto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CarModelResponseDto {

    private Long id;
    private Long brandId;
    private String brandName;
    private String name;
}
