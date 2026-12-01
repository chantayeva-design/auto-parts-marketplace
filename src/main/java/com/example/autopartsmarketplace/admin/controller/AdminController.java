package com.example.autopartsmarketplace.admin.controller;

import com.example.autopartsmarketplace.admin.dto.UpdateUserRoleRequestDto;
import com.example.autopartsmarketplace.admin.service.AdminService;
import com.example.autopartsmarketplace.constants.ApiPaths;
import com.example.autopartsmarketplace.response.ApiResponse;
import com.example.autopartsmarketplace.user.dto.UserResponseDto;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.example.autopartsmarketplace.user.entity.UserEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;

@RestController
@RequestMapping(ApiPaths.admin)
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    @PatchMapping("/users/{userId}/roles")
    public ApiResponse<UserResponseDto> addRole(
            @PathVariable
            @Positive(message = "İstifadəçi id müsbət rəqəm olmalıdır")
            Long userId,
            @Valid @RequestBody
            UpdateUserRoleRequestDto requestDto
    ) {
        return ApiResponse.success(
                adminService.addRole(
                        userId,
                        requestDto.getRole()
                ),
                "İstifadəçiyə rol əlavə edildi"
        );
    }

    @DeleteMapping("/users/{userId}")
    public ApiResponse<Void> deleteUser(
            @AuthenticationPrincipal UserEntity adminEntity,
            @PathVariable
            @Positive(message = "İstifadəçi id müsbət rəqəm olmalıdır")
            Long userId
    ) {
        adminService.deleteUser(adminEntity, userId);

        return ApiResponse.success(
                null,
                "İstifadəçi silindi"
        );
    }
}
