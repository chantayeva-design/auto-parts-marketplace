package com.example.autopartsmarketplace.address.repository;

import com.example.autopartsmarketplace.address.entity.UserAddressEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserAddressRepository
        extends JpaRepository<UserAddressEntity, Long> {

    List<UserAddressEntity>
    findAllByUserIdAndDeletedFalseOrderByDefaultAddressDescCreatedAtDesc(
            Long userId
    );

    Optional<UserAddressEntity> findByIdAndUserIdAndDeletedFalse(
            Long id,
            Long userId
    );

    boolean existsByUserIdAndDeletedFalse(Long userId);
}