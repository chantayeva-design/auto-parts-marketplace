package com.example.autopartsmarketplace.address.service

import com.example.autopartsmarketplace.address.dto.CreateUserAddressRequestDto
import com.example.autopartsmarketplace.address.dto.UserAddressResponseDto
import com.example.autopartsmarketplace.address.entity.UserAddressEntity
import com.example.autopartsmarketplace.address.mapper.UserAddressMapper
import com.example.autopartsmarketplace.address.repository.UserAddressRepository
import com.example.autopartsmarketplace.address.service.impl.UserAddressServiceImpl
import com.example.autopartsmarketplace.user.entity.UserEntity
import spock.lang.Specification

import java.util.Optional

class UserAddressServiceSpec extends Specification {

    UserAddressRepository addressRepository = Mock()
    UserAddressMapper addressMapper = Mock()

    UserAddressService addressService = new UserAddressServiceImpl(
            addressRepository,
            addressMapper
    )

    def "should make first user address default"() {
        given:
        def user = new UserEntity()
        user.setId(1L)

        def requestDto = new CreateUserAddressRequestDto()
        requestDto.setTitle("Ev")
        requestDto.setCity("Bakı")
        requestDto.setAddressLine("Nizami küçəsi 1")

        def responseDto = new UserAddressResponseDto()
        responseDto.setId(1L)
        responseDto.setTitle("Ev")
        responseDto.setDefaultAddress(true)

        addressRepository
                .findAllByUserIdAndDeletedFalseOrderByDefaultAddressDescCreatedAtDesc(
                        1L
                ) >> []

        addressMapper.toResponseDto(_ as UserAddressEntity) >>
                responseDto

        when:
        def result = addressService.createAddress(
                user,
                requestDto
        )

        then:
        result == responseDto

        1 * addressRepository.save({
            it.user == user
            it.title == "Ev"
            it.city == "Bakı"
            it.addressLine == "Nizami küçəsi 1"
            it.defaultAddress == true
            it.deleted == false
        }) >> { UserAddressEntity savedAddress ->
            savedAddress
        }
    }

    def "should set next address as default after deleting current default"() {
        given:
        def user = new UserEntity()
        user.setId(1L)

        def defaultAddress = new UserAddressEntity()
        defaultAddress.setId(1L)
        defaultAddress.setUser(user)
        defaultAddress.setDefaultAddress(true)

        def nextAddress = new UserAddressEntity()
        nextAddress.setId(2L)
        nextAddress.setUser(user)
        nextAddress.setDefaultAddress(false)

        addressRepository.findByIdAndUserIdAndDeletedFalse(
                1L,
                1L
        ) >> Optional.of(defaultAddress)

        addressRepository
                .findAllByUserIdAndDeletedFalseOrderByDefaultAddressDescCreatedAtDesc(
                        1L
                ) >> [nextAddress]

        when:
        addressService.deleteAddress(user, 1L)

        then:
        defaultAddress.deleted == true
        defaultAddress.deletedAt != null
        nextAddress.defaultAddress == true

        1 * addressRepository.save(defaultAddress)
        1 * addressRepository.save(nextAddress)
    }
}