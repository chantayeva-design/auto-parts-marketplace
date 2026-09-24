package com.example.autopartsmarketplace.catalog.repository;
import com.example.autopartsmarketplace.catalog.entity.PartEntity;
import com.example.autopartsmarketplace.enums.PartCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PartRepository extends JpaRepository<PartEntity, Long> {

    List<PartEntity> findDistinctByCompatibleModelsIdAndActiveTrue(
            Long carModelId
    );

    List<PartEntity> findDistinctByCompatibleModelsIdAndCategoryAndActiveTrue(
            Long carModelId,
            PartCategory category
    );
}
