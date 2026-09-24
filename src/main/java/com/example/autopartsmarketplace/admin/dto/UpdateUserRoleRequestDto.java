package com.example.autopartsmarketplace.admin.dto;

import com.example.autopartsmarketplace.enums.Role;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateUserRoleRequestDto {

    @NotNull(message = "Rol daxil edilməlidir")
    private Role role;
}
