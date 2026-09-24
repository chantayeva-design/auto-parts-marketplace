package com.example.autopartsmarketplace.message.repository;

import com.example.autopartsmarketplace.message.entity.MarketplaceMessageEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MarketplaceMessageRepository
        extends JpaRepository<MarketplaceMessageEntity, Long> {

    @Query("""
            SELECT message
            FROM MarketplaceMessageEntity message
            WHERE (message.sender.id = :firstUserId
                AND message.recipient.id = :secondUserId)
               OR (message.sender.id = :secondUserId
                AND message.recipient.id = :firstUserId)
            ORDER BY message.createdAt ASC
            """)
    List<MarketplaceMessageEntity> findConversation(
            @Param("firstUserId") Long firstUserId,
            @Param("secondUserId") Long secondUserId
    );
}
