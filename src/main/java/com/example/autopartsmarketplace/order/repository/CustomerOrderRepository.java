package com.example.autopartsmarketplace.order.repository;

import com.example.autopartsmarketplace.order.entity.CustomerOrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CustomerOrderRepository
        extends JpaRepository<CustomerOrderEntity, Long> {

    List<CustomerOrderEntity> findAllByCustomerIdOrderByCreatedAtDesc(
            Long customerId
    );
}