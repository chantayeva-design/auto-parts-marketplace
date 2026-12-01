package com.example.autopartsmarketplace.wallet.controller;

import com.example.autopartsmarketplace.constants.ApiPaths;
import com.example.autopartsmarketplace.response.ApiResponse;
import com.example.autopartsmarketplace.user.entity.UserEntity;
import com.example.autopartsmarketplace.wallet.dto.TopUpWalletRequestDto;
import com.example.autopartsmarketplace.wallet.dto.WalletResponseDto;
import com.example.autopartsmarketplace.wallet.dto.WalletTransactionResponseDto;
import com.example.autopartsmarketplace.wallet.service.WalletService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(ApiPaths.wallet)
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class WalletController {

    private final WalletService walletService;

    @GetMapping
    public ApiResponse<WalletResponseDto> getMyWallet(
            @AuthenticationPrincipal UserEntity userEntity
    ) {
        return ApiResponse.success(
                walletService.getMyWallet(userEntity),
                "Balans məlumatı"
        );
    }

    @PostMapping("/top-up")
    public ApiResponse<WalletResponseDto> topUp(
            @AuthenticationPrincipal UserEntity userEntity,
            @Valid @RequestBody TopUpWalletRequestDto requestDto
    ) {
        return ApiResponse.success(
                walletService.topUp(userEntity, requestDto),
                "Balans uğurla artırıldı"
        );
    }

    @GetMapping("/transactions")
    public ApiResponse<List<WalletTransactionResponseDto>>
    getMyTransactions(
            @AuthenticationPrincipal UserEntity userEntity
    ) {
        return ApiResponse.success(
                walletService.getMyTransactions(userEntity),
                "Balans əməliyyatları"
        );
    }
}
