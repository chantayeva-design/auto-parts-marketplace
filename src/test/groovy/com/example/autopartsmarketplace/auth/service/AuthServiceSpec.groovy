package com.example.autopartsmarketplace.auth.service
import com.example.autopartsmarketplace.auth.dto.RegisterRequestDto
import com.example.autopartsmarketplace.exception.BusinessException
import com.example.autopartsmarketplace.enums.Role
import com.example.autopartsmarketplace.security.JwtService
import com.example.autopartsmarketplace.user.dto.UserResponseDto
import com.example.autopartsmarketplace.user.entity.UserEntity
import com.example.autopartsmarketplace.user.mapper.UserMapper
import com.example.autopartsmarketplace.user.repository.UserRepository
import org.springframework.security.crypto.password.PasswordEncoder
import spock.lang.Specification
import com.example.autopartsmarketplace.auth.service.impl.AuthServiceImpl

import java.util.Set

class AuthServiceSpec extends Specification {

    UserRepository userRepository = Mock()
    UserMapper userMapper = Mock()
    PasswordEncoder passwordEncoder = Mock()
    JwtService jwtService = Mock()

    AuthService authService = new AuthServiceImpl(
            userRepository,
            userMapper,
            passwordEncoder,
            jwtService
    )

    def "should register customer when email does not exist"() {
        given:
        def requestDto = new RegisterRequestDto()
        requestDto.setFullName("Aysel Aliyeva")
        requestDto.setEmail("aysel@example.com")
        requestDto.setPassword("password123")

        def savedUser = new UserEntity()
        savedUser.setId(1L)
        savedUser.setFullName("Aysel Aliyeva")
        savedUser.setEmail("aysel@example.com")
        savedUser.setRoles(Set.of(Role.CUSTOMER))

        def responseDto = new UserResponseDto()
        responseDto.setId(1L)
        responseDto.setFullName("Aysel Aliyeva")
        responseDto.setEmail("aysel@example.com")
        responseDto.setRoles(Set.of(Role.CUSTOMER))

        userRepository.existsByEmailIgnoreCase("aysel@example.com") >> false
        passwordEncoder.encode("password123") >> "encodedPassword"
        userMapper.toResponseDto(savedUser) >> responseDto

        when:
        def result = authService.register(requestDto)

        then:
        result == responseDto

        1 * userRepository.save({
            it.fullName == "Aysel Aliyeva"
            it.email == "aysel@example.com"
            it.password == "encodedPassword"
            it.active == true
            it.roles == Set.of(Role.CUSTOMER)
        }) >> savedUser
    }

    def "should throw exception when email already exists"() {
        given:
        def requestDto = new RegisterRequestDto()
        requestDto.setFullName("Aysel Aliyeva")
        requestDto.setEmail("aysel@example.com")
        requestDto.setPassword("password123")

        userRepository.existsByEmailIgnoreCase("aysel@example.com") >> true

        when:
        authService.register(requestDto)

        then:
        def exception = thrown(BusinessException)

        exception.message ==
                "Bu e-poçt ilə istifadəçi artıq mövcuddur"

        0 * passwordEncoder.encode(_)
        0 * userRepository.save(_)
    }
}