package com.example.autopartsmarketplace.catalog.repository;

import com.example.autopartsmarketplace.catalog.entity.PartEntity;
import com.example.autopartsmarketplace.enums.PartCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PartRepository extends JpaRepository<PartEntity, Long> {

    Page<PartEntity>
    findDistinctByCompatibleModelsIdAndActiveTrueAndDeletedFalse(
            Long carModelId,
            Pageable pageable
    );

    Page<PartEntity>
    findDistinctByCompatibleModelsIdAndCategoryAndActiveTrueAndDeletedFalse(
            Long carModelId,
            PartCategory category,
            Pageable pageable
    );

    boolean existsByArticleIgnoreCaseAndDeletedFalse(
            String article
    );
}
