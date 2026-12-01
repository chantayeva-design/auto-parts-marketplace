package com.example.autopartsmarketplace.user.repository;
import com.example.autopartsmarketplace.user.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<UserEntity, Long> {

    Optional<UserEntity> findByEmailIgnoreCase(String email);

    Optional<UserEntity> findByEmailIgnoreCaseAndDeletedFalse(
            String email
    );

    boolean existsByEmailIgnoreCase(String email);

}
