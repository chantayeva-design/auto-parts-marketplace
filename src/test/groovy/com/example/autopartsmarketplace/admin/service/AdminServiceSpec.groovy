package com.example.autopartsmarketplace.admin.service

import com.example.autopartsmarketplace.admin.service.impl.AdminServiceImpl
import com.example.autopartsmarketplace.enums.Role
import com.example.autopartsmarketplace.exception.ResourceNotFoundException
import com.example.autopartsmarketplace.user.dto.UserResponseDto
import com.example.autopartsmarketplace.user.entity.UserEntity
import com.example.autopartsmarketplace.user.mapper.UserMapper
import com.example.autopartsmarketplace.user.repository.UserRepository
import spock.lang.Specification
import com.example.autopartsmarketplace.exception.BusinessException
import java.util.HashSet

import java.util.Optional
import java.util.Set

class AdminServiceSpec extends Specification {

    UserRepository userRepository = Mock()
    UserMapper userMapper = Mock()

    AdminService adminService = new AdminServiceImpl(
            userRepository,
            userMapper
    )

    def "should add seller role without removing customer role"() {
        given:
        def user = new UserEntity()
        user.setId(1L)
        user.setFullName("Aysel Aliyeva")
        def initialRoles = new HashSet<Role>()
        initialRoles.add(Role.CUSTOMER)
        user.setRoles(initialRoles)

        def responseDto = new UserResponseDto()
        responseDto.setId(1L)
        responseDto.setFullName("Aysel Aliyeva")
        responseDto.setRoles(
                Set.of(Role.CUSTOMER, Role.SELLER)
        )

        when:
        def result = adminService.addRole(1L, Role.SELLER)

        then:
        result == responseDto
        user.getRoles().contains(Role.CUSTOMER)
        user.getRoles().contains(Role.SELLER)
        1 * userRepository.findById(1L) >> Optional.of(user)
        1 * userMapper.toResponseDto(user) >> responseDto
    }

    def "should throw exception when user does not exist"() {
        given:
        userRepository.findById(99L) >> Optional.empty()

        when:
        adminService.addRole(99L, Role.SELLER)

        then:
        def exception = thrown(ResourceNotFoundException)
        exception.message == "İstifadəçi tapılmadı"

        0 * userMapper._
    }

    def "should soft delete user when admin deletes another user"() {
        given:
        def admin = new UserEntity()
        admin.setId(1L)

        def user = new UserEntity()
        user.setId(2L)
        user.setActive(true)
        user.setDeleted(false)

        when:
        adminService.deleteUser(admin, 2L)

        then:
        1 * userRepository.findById(2L) >>
                Optional.of(user)

        1 * userRepository.save({
            it.deleted == true
            it.deletedAt != null
            it.active == false
        }) >> { UserEntity savedUser ->
            savedUser
        }
    }

    def "should reject deleting own admin account"() {
        given:
        def admin = new UserEntity()
        admin.setId(1L)

        when:
        adminService.deleteUser(admin, 1L)

        then:
        def exception = thrown(BusinessException)
        exception.message ==
                "Administrator öz hesabını silə bilməz"

        0 * userRepository._
    }
}
