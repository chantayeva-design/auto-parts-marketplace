package com.example.autopartsmarketplace.message.controller;


import com.example.autopartsmarketplace.constants.ApiPaths;
import com.example.autopartsmarketplace.response.ApiResponse;
import com.example.autopartsmarketplace.message.dto.MessageResponseDto;
import com.example.autopartsmarketplace.message.dto.SendMessageRequestDto;
import com.example.autopartsmarketplace.message.service.MarketplaceMessageService;
import com.example.autopartsmarketplace.user.entity.UserEntity;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.example.autopartsmarketplace.response.PageResponseDto;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestParam;

@Validated
@RestController
@RequestMapping(ApiPaths.messages)
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class MessageController {

    private final MarketplaceMessageService messageService;

    @PostMapping
    public ResponseEntity<ApiResponse<MessageResponseDto>> sendMessage(
            @AuthenticationPrincipal UserEntity senderEntity,
            @Valid @RequestBody SendMessageRequestDto requestDto
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success(
                        messageService.sendMessage(
                                senderEntity,
                                requestDto
                        ),
                        "Mesaj göndərildi"
                )
        );
    }

    @GetMapping("/conversation/{otherUserId}")
    public ApiResponse<PageResponseDto<MessageResponseDto>>
    getConversation(
            @AuthenticationPrincipal UserEntity currentUserEntity,
            @PathVariable
            @Positive(message = "İstifadəçi id müsbət rəqəm olmalıdır")
            Long otherUserId,

            @RequestParam(defaultValue = "0")
            @Min(value = 0, message = "Səhifə nömrəsi mənfi ola bilməz")
            int page,

            @RequestParam(defaultValue = "20")
            @Min(value = 1, message = "Səhifə ölçüsü ən azı 1 olmalıdır")
            @Max(value = 100, message = "Səhifə ölçüsü ən çox 100 ola bilər")
            int size
    ) {
        return ApiResponse.success(
                messageService.getConversation(
                        currentUserEntity,
                        otherUserId,
                        page,
                        size
                ),
                "Yazışma"
        );
    }
}
