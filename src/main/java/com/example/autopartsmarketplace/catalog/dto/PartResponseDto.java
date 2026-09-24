package com.example.autopartsmarketplace.catalog.dto;

import com.example.autopartsmarketplace.enums.PartCategory;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PartResponseDto {

    private Long id;
    private String article;
    private String name;
    private String manufacturer;
    private PartCategory category;
    private String description;
}
