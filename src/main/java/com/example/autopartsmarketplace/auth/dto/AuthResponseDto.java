package com.example.autopartsmarketplace.auth.dto;
import com.example.autopartsmarketplace.enums.Role;
import lombok.Builder;
import lombok.Getter;

import java.util.Set;

@Getter
@Builder
public class AuthResponseDto {

    private String accessToken;
    private String tokenType;

    private Long userId;
    private String fullName;
    private String email;
    private Set<Role> roles;
}
