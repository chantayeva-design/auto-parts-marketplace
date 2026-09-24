package com.example.autopartsmarketplace.admin.service;

import com.example.autopartsmarketplace.exception.ResourceNotFoundException;
import com.example.autopartsmarketplace.enums.Role;
import com.example.autopartsmarketplace.user.dto.UserResponseDto;
import com.example.autopartsmarketplace.user.entity.UserEntity;
import com.example.autopartsmarketplace.user.mapper.UserMapper;
import com.example.autopartsmarketplace.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Transactional
    public UserResponseDto addRole(
            Long userId,
            Role role
    ) {
        UserEntity userEntity = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "İstifadəçi tapılmadı"
                ));

        HashSet<Role> roles = new HashSet<>(
                userEntity.getRoles()
        );

        roles.add(role);

        userEntity.setRoles(roles);

        return userMapper.toResponseDto(userEntity);
    }
}
