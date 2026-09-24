package com.example.autopartsmarketplace.auth.service;
import com.example.autopartsmarketplace.auth.dto.AuthResponseDto;
import com.example.autopartsmarketplace.auth.dto.LoginRequestDto;
import com.example.autopartsmarketplace.auth.dto.RegisterRequestDto;
import com.example.autopartsmarketplace.exception.BusinessException;
import com.example.autopartsmarketplace.enums.Role;
import com.example.autopartsmarketplace.user.dto.UserResponseDto;
import com.example.autopartsmarketplace.user.entity.UserEntity;
import com.example.autopartsmarketplace.user.mapper.UserMapper;
import com.example.autopartsmarketplace.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.autopartsmarketplace.security.JwtService;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public UserResponseDto register(RegisterRequestDto requestDto) {
        boolean userExists =
                userRepository.existsByEmailIgnoreCase(requestDto.getEmail());

        if (userExists) {
            throw new BusinessException(
                    "Bu e-poçt ilə istifadəçi artıq mövcuddur"
            );
        }

        UserEntity userEntity = new UserEntity();

        userEntity.setFullName(requestDto.getFullName().trim());
        userEntity.setEmail(requestDto.getEmail().trim().toLowerCase());

        String encodedPassword =
                passwordEncoder.encode(requestDto.getPassword());

        userEntity.setPassword(encodedPassword);
        userEntity.setActive(true);
        userEntity.setRoles(Set.of(Role.CUSTOMER));

        UserEntity savedUser = userRepository.save(userEntity);

        return userMapper.toResponseDto(savedUser);
    }
    @Transactional(readOnly = true)
    public AuthResponseDto login(LoginRequestDto requestDto) {
        UserEntity userEntity = userRepository
                .findByEmailIgnoreCase(requestDto.getEmail().trim())
                .orElseThrow(() -> new BusinessException(
                        "E-poçt və ya şifrə yanlışdır"
                ));

        boolean passwordMatches = passwordEncoder.matches(
                requestDto.getPassword(),
                userEntity.getPassword()
        );

        if (!passwordMatches) {
            throw new BusinessException(
                    "E-poçt və ya şifrə yanlışdır"
            );
        }

        if (!userEntity.getActive()) {
            throw new BusinessException(
                    "Bu istifadəçi deaktiv edilib"
            );
        }

        String token = jwtService.generateToken(userEntity);

        return AuthResponseDto.builder()
                .accessToken(token)
                .tokenType("Bearer")
                .userId(userEntity.getId())
                .fullName(userEntity.getFullName())
                .email(userEntity.getEmail())
                .roles(userEntity.getRoles())
                .build();
    }
}