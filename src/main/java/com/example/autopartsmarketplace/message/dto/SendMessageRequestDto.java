package com.example.autopartsmarketplace.message.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SendMessageRequestDto {

    @NotNull(message = "Alıcı id daxil edilməlidir")
    @Positive(message = "Alıcı id müsbət rəqəm olmalıdır")
    private Long recipientId;

    @NotBlank(message = "Mesaj mətni daxil edilməlidir")
    @Size(
            max = 1000,
            message = "Mesaj maksimum 1000 simvol ola bilər"
    )
    private String text;
}