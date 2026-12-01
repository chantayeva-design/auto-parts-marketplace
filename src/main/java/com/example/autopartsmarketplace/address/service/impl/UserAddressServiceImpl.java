package com.example.autopartsmarketplace.address.service.impl;

import com.example.autopartsmarketplace.address.dto.CreateUserAddressRequestDto;
import com.example.autopartsmarketplace.address.dto.UserAddressResponseDto;
import com.example.autopartsmarketplace.address.entity.UserAddressEntity;
import com.example.autopartsmarketplace.address.mapper.UserAddressMapper;
import com.example.autopartsmarketplace.address.repository.UserAddressRepository;
import com.example.autopartsmarketplace.address.service.UserAddressService;
import com.example.autopartsmarketplace.exception.BusinessException;
import com.example.autopartsmarketplace.exception.ResourceNotFoundException;
import com.example.autopartsmarketplace.user.entity.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserAddressServiceImpl implements UserAddressService {

    private final UserAddressRepository addressRepository;
    private final UserAddressMapper addressMapper;

    @Override
    @Transactional
    public UserAddressResponseDto createAddress(
            UserEntity userEntity,
            CreateUserAddressRequestDto requestDto
    ) {
        validateCoordinates(
                requestDto.getLatitude(),
                requestDto.getLongitude()
        );

        List<UserAddressEntity> activeAddresses =
                getActiveAddresses(userEntity.getId());

        boolean makeDefault = activeAddresses.isEmpty()
                || Boolean.TRUE.equals(
                requestDto.getDefaultAddress()
        );

        if (makeDefault) {
            activeAddresses.forEach(
                    address -> address.setDefaultAddress(false)
            );

            addressRepository.saveAll(activeAddresses);
        }

        UserAddressEntity addressEntity = new UserAddressEntity();
        addressEntity.setUser(userEntity);
        addressEntity.setTitle(requestDto.getTitle().trim());
        addressEntity.setCity(requestDto.getCity().trim());
        addressEntity.setAddressLine(
                requestDto.getAddressLine().trim()
        );
        addressEntity.setLatitude(requestDto.getLatitude());
        addressEntity.setLongitude(requestDto.getLongitude());
        addressEntity.setDefaultAddress(makeDefault);

        UserAddressEntity savedAddress =
                addressRepository.save(addressEntity);

        return addressMapper.toResponseDto(savedAddress);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserAddressResponseDto> getMyAddresses(
            UserEntity userEntity
    ) {
        return getActiveAddresses(userEntity.getId())
                .stream()
                .map(addressMapper::toResponseDto)
                .toList();
    }

    @Override
    @Transactional
    public UserAddressResponseDto setDefaultAddress(
            UserEntity userEntity,
            Long addressId
    ) {
        UserAddressEntity selectedAddress = getUserAddress(
                userEntity.getId(),
                addressId
        );

        List<UserAddressEntity> activeAddresses =
                getActiveAddresses(userEntity.getId());

        activeAddresses.forEach(address ->
                address.setDefaultAddress(
                        address.getId().equals(
                                selectedAddress.getId()
                        )
                )
        );

        addressRepository.saveAll(activeAddresses);

        return addressMapper.toResponseDto(selectedAddress);
    }

    @Override
    @Transactional
    public void deleteAddress(
            UserEntity userEntity,
            Long addressId
    ) {
        UserAddressEntity addressEntity = getUserAddress(
                userEntity.getId(),
                addressId
        );

        boolean wasDefault = Boolean.TRUE.equals(
                addressEntity.getDefaultAddress()
        );

        addressEntity.markDeleted();
        addressRepository.save(addressEntity);

        if (wasDefault) {
            getActiveAddresses(userEntity.getId())
                    .stream()
                    .findFirst()
                    .ifPresent(nextAddress -> {
                        nextAddress.setDefaultAddress(true);
                        addressRepository.save(nextAddress);
                    });
        }
    }

    @Override
    @Transactional(readOnly = true)
    public UserAddressEntity getAddressForCheckout(
            UserEntity userEntity,
            Long addressId
    ) {
        if (addressId != null) {
            return getUserAddress(userEntity.getId(), addressId);
        }

        return getActiveAddresses(userEntity.getId())
                .stream()
                .filter(address -> Boolean.TRUE.equals(
                        address.getDefaultAddress()
                ))
                .findFirst()
                .orElseThrow(() -> new BusinessException(
                        "Sifariş üçün əsas ünvan tapılmadı"
                ));
    }

    private List<UserAddressEntity> getActiveAddresses(
            Long userId
    ) {
        return addressRepository
                .findAllByUserIdAndDeletedFalseOrderByDefaultAddressDescCreatedAtDesc(
                        userId
                );
    }

    private UserAddressEntity getUserAddress(
            Long userId,
            Long addressId
    ) {
        return addressRepository
                .findByIdAndUserIdAndDeletedFalse(
                        addressId,
                        userId
                )
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Ünvan tapılmadı"
                ));
    }

    private void validateCoordinates(
            Double latitude,
            Double longitude
    ) {
        boolean onlyOneCoordinateExists =
                (latitude == null && longitude != null)
                        || (latitude != null && longitude == null);

        if (onlyOneCoordinateExists) {
            throw new BusinessException(
                    "Enlik və uzunluq birlikdə göndərilməlidir"
            );
        }
    }
}