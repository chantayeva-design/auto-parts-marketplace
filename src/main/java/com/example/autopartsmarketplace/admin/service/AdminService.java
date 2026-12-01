package com.example.autopartsmarketplace.admin.service;

import com.example.autopartsmarketplace.enums.Role;
import com.example.autopartsmarketplace.user.dto.UserResponseDto;
import com.example.autopartsmarketplace.user.entity.UserEntity;

public interface AdminService {

    UserResponseDto addRole(
            Long userId,
            Role role
    );

    void deleteUser(
            UserEntity adminEntity,
            Long userId
    );
}
