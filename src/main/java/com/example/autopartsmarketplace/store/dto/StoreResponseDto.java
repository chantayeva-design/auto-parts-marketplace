package com.example.autopartsmarketplace.store.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class StoreResponseDto {

    private Long id;
    private String name;
    private String address;
    private Double latitude;
    private Double longitude;
    private Boolean active;
    private LocalDateTime createdAt;
}