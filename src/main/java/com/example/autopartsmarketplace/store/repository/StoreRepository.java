package com.example.autopartsmarketplace.store.repository;

import com.example.autopartsmarketplace.store.entity.StoreEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StoreRepository extends JpaRepository<StoreEntity, Long> {

    List<StoreEntity> findAllByActiveTrue();
}
