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

public interface AuthService {

    UserResponseDto register(RegisterRequestDto requestDto);

    AuthResponseDto login(LoginRequestDto requestDto);
}