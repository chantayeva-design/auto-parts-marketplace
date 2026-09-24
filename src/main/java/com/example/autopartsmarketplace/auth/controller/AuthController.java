package com.example.autopartsmarketplace.auth.controller;
import com.example.autopartsmarketplace.auth.dto.RegisterRequestDto;
import com.example.autopartsmarketplace.auth.service.AuthService;
import com.example.autopartsmarketplace.constants.ApiPaths;
import com.example.autopartsmarketplace.response.ApiResponse;
import com.example.autopartsmarketplace.user.dto.UserResponseDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.example.autopartsmarketplace.auth.dto.AuthResponseDto;
import com.example.autopartsmarketplace.auth.dto.LoginRequestDto;

@RestController
@RequestMapping(ApiPaths.auth)
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserResponseDto>> register(
            @Valid @RequestBody RegisterRequestDto requestDto
    ) {
        UserResponseDto responseDto =
                authService.register(requestDto);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success(
                        responseDto,
                        "Qeydiyyat uğurla tamamlandı"
                )
        );
    }
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponseDto>> login(
            @Valid @RequestBody LoginRequestDto requestDto
    ) {
        AuthResponseDto responseDto =
                authService.login(requestDto);

        return ResponseEntity.ok(
                ApiResponse.success(responseDto, "Giriş uğurludur")
        );
    }
}
