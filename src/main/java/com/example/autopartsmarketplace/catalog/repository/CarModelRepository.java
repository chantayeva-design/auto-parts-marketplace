package com.example.autopartsmarketplace.catalog.repository;
import com.example.autopartsmarketplace.catalog.entity.CarModelEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CarModelRepository
        extends JpaRepository<CarModelEntity, Long> {

    List<CarModelEntity> findByBrandIdAndActiveTrueOrderByNameAsc(
            Long brandId
    );
}
