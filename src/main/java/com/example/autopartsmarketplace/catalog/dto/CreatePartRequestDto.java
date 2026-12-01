package com.example.autopartsmarketplace.catalog.dto;

import com.example.autopartsmarketplace.enums.PartCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
public class CreatePartRequestDto {

    @NotBlank(message = "Məqalə kodu daxil edilməlidir")
    @Size(max = 100)
    private String article;

    @NotBlank(message = "Hissə adı daxil edilməlidir")
    @Size(max = 200)
    private String name;

    @NotBlank(message = "İstehsalçı daxil edilməlidir")
    @Size(max = 100)
    private String manufacturer;

    @NotNull(message = "Kateqoriya daxil edilməlidir")
    private PartCategory category;

    @Size(max = 1000)
    private String description;

    @NotEmpty(message = "Ən azı bir avtomobil modeli seçilməlidir")
    private Set<@NotNull @Positive Long> compatibleModelIds;
}