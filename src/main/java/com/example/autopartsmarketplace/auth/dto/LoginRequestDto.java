package com.example.autopartsmarketplace.auth.dto;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginRequestDto {

    @NotBlank(message = "E-poçt daxil edilməlidir")
    @Email(message = "E-poçt formatı düzgün deyil")
    private String email;

    @NotBlank(message = "Şifrə daxil edilməlidir")
    private String password;
}
