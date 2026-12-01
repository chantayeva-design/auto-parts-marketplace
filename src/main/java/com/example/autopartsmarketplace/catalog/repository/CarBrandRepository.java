package com.example.autopartsmarketplace.catalog.repository;

import com.example.autopartsmarketplace.catalog.entity.CarBrandEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

import java.util.List;

public interface CarBrandRepository
        extends JpaRepository<CarBrandEntity, Long> {

    List<CarBrandEntity>
    findAllByActiveTrueAndDeletedFalseOrderByNameAsc();

    boolean existsByIdAndActiveTrueAndDeletedFalse(
            Long id
    );

    Optional<CarBrandEntity>
    findByIdAndActiveTrueAndDeletedFalse(
            Long id
    );
}
