package com.example.autopartsmarketplace.catalog.controller;

import com.example.autopartsmarketplace.catalog.dto.CarModelResponseDto;
import com.example.autopartsmarketplace.catalog.dto.CreateCarModelRequestDto;
import com.example.autopartsmarketplace.catalog.dto.CreatePartRequestDto;
import com.example.autopartsmarketplace.catalog.dto.PartResponseDto;
import com.example.autopartsmarketplace.catalog.service.AdminCatalogService;
import com.example.autopartsmarketplace.constants.ApiPaths;
import com.example.autopartsmarketplace.response.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.admin + "/catalog")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@SecurityRequirement(name = "bearerAuth")
public class AdminCatalogController {

    private final AdminCatalogService adminCatalogService;

    @PostMapping("/models")
    public ResponseEntity<ApiResponse<CarModelResponseDto>>
    createCarModel(
            @Valid @RequestBody
            CreateCarModelRequestDto requestDto
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success(
                        adminCatalogService.createCarModel(requestDto),
                        "Avtomobil modeli uğurla əlavə edildi"
                )
        );
    }

    @PostMapping("/parts")
    public ResponseEntity<ApiResponse<PartResponseDto>>
    createPart(
            @Valid @RequestBody
            CreatePartRequestDto requestDto
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success(
                        adminCatalogService.createPart(requestDto),
                        "Ehtiyat hissəsi uğurla əlavə edildi"
                )
        );
    }
}