package com.example.autopartsmarketplace.admin.service.impl;

import com.example.autopartsmarketplace.admin.service.AdminService;
import com.example.autopartsmarketplace.enums.Role;
import com.example.autopartsmarketplace.exception.ResourceNotFoundException;
import com.example.autopartsmarketplace.user.dto.UserResponseDto;
import com.example.autopartsmarketplace.user.entity.UserEntity;
import com.example.autopartsmarketplace.user.mapper.UserMapper;
import com.example.autopartsmarketplace.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.autopartsmarketplace.exception.BusinessException;

import java.util.HashSet;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Override
    @Transactional
    public UserResponseDto addRole(
            Long userId,
            Role role
    ) {
        UserEntity userEntity = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "İstifadəçi tapılmadı"
                ));

        HashSet<Role> roles = new HashSet<>(userEntity.getRoles());
        roles.add(role);

        userEntity.setRoles(roles);

        log.info(
                "Role added: userId={}, role={}, allRoles={}",
                userId,
                role,
                roles
        );

        return userMapper.toResponseDto(userEntity);
    }

    @Override
    @Transactional
    public void deleteUser(
            UserEntity adminEntity,
            Long userId
    ) {
        if (adminEntity.getId().equals(userId)) {
            throw new BusinessException(
                    "Administrator öz hesabını silə bilməz"
            );
        }

        UserEntity userEntity = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "İstifadəçi tapılmadı"
                ));

        if (Boolean.TRUE.equals(userEntity.getDeleted())) {
            throw new BusinessException(
                    "Bu istifadəçi artıq silinib"
            );
        }

        userEntity.markDeleted();

        userRepository.save(userEntity);

        log.info(
                "User soft deleted: userId={}, deletedByAdminId={}",
                userId,
                adminEntity.getId()
        );
    }
}