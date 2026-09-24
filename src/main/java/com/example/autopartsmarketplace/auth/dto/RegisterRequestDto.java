package com.example.autopartsmarketplace.auth.dto;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterRequestDto {

    @NotBlank(message = "Ad soyad daxil edilməlidir")
    @Size(max = 120, message = "Ad soyad maksimum 120 simvol ola bilər")
    private String fullName;

    @NotBlank(message = "E-poçt daxil edilməlidir")
    @Email(message = "E-poçt formatı düzgün deyil")
    private String email;

    @NotBlank(message = "Şifrə daxil edilməlidir")
    @Size(
            min = 8,
            max = 72,
            message = "Şifrə 8-72 simvol arasında olmalıdır"
    )
    private String password;
}
