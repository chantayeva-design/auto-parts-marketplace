package com.example.autopartsmarketplace.order.repository;
import com.example.autopartsmarketplace.order.entity.OrderItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderItemRepository
        extends JpaRepository<OrderItemEntity, Long> {

    List<OrderItemEntity> findAllByOrderId(Long orderId);

    boolean existsByOrderIdAndStoreOfferStoreSellerId(
            Long orderId,
            Long sellerId
    );
}