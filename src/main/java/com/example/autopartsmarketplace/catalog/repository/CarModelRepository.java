package com.example.autopartsmarketplace.catalog.repository;
import com.example.autopartsmarketplace.catalog.entity.CarModelEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Set;

import java.util.List;

public interface CarModelRepository
        extends JpaRepository<CarModelEntity, Long> {

    List<CarModelEntity>
    findByBrandIdAndActiveTrueAndDeletedFalseAndBrandActiveTrueAndBrandDeletedFalseOrderByNameAsc(
            Long brandId
    );

    boolean existsByIdAndActiveTrueAndDeletedFalse(
            Long id
    );

    boolean existsByBrandIdAndNameIgnoreCaseAndDeletedFalse(
            Long brandId,
            String name
    );
    List<CarModelEntity>
    findAllByIdInAndActiveTrueAndDeletedFalse(
            Set<Long> ids
    );
}
