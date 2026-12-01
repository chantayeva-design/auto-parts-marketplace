package com.example.autopartsmarketplace.address.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class UserAddressResponseDto {

    private Long id;
    private String title;
    private String city;
    private String addressLine;
    private Double latitude;
    private Double longitude;
    private Boolean defaultAddress;
    private LocalDateTime createdAt;
}