package com.example.autopartsmarketplace.store.service

import com.example.autopartsmarketplace.catalog.entity.PartEntity
import com.example.autopartsmarketplace.catalog.repository.PartRepository
import com.example.autopartsmarketplace.enums.OfferSortType
import com.example.autopartsmarketplace.exception.BusinessException
import com.example.autopartsmarketplace.store.dto.CreateStoreOfferRequestDto
import com.example.autopartsmarketplace.store.dto.StoreOfferResponseDto
import com.example.autopartsmarketplace.store.dto.UpdateStockRequestDto
import com.example.autopartsmarketplace.store.entity.StoreEntity
import com.example.autopartsmarketplace.store.entity.StoreOfferEntity
import com.example.autopartsmarketplace.store.mapper.StoreOfferMapper
import com.example.autopartsmarketplace.store.repository.StoreOfferRepository
import com.example.autopartsmarketplace.store.repository.StoreRepository
import com.example.autopartsmarketplace.store.service.impl.StoreOfferServiceImpl
import com.example.autopartsmarketplace.user.entity.UserEntity
import spock.lang.Specification

import java.math.BigDecimal
import java.util.Optional

class StoreOfferServiceSpec extends Specification {

    StoreOfferRepository storeOfferRepository = Mock()
    PartRepository partRepository = Mock()
    StoreOfferMapper storeOfferMapper = Mock()
    StoreRepository storeRepository = Mock()

    StoreOfferService storeOfferService =
            new StoreOfferServiceImpl(
                    storeOfferRepository,
                    partRepository,
                    storeOfferMapper,
                    storeRepository
            )

    def "should reject invalid price range"() {
        when:
        storeOfferService.getOffersByPart(
                1L,
                new BigDecimal("100"),
                new BigDecimal("50"),
                null,
                null,
                OfferSortType.PRICE,
                0,
                10
        )

        then:
        def exception = thrown(BusinessException)
        exception.message ==
                "Minimum qiymət maksimum qiymətdən böyük ola bilməz"

        1 * partRepository.existsById(1L) >> true
        0 * storeOfferRepository._
    }

    def "should create offer when store belongs to seller"() {
        given:
        def seller = new UserEntity()
        seller.setId(1L)

        def store = new StoreEntity()
        store.setId(2L)

        def part = new PartEntity()
        part.setId(3L)

        def requestDto = new CreateStoreOfferRequestDto()
        requestDto.setStoreId(2L)
        requestDto.setPartId(3L)
        requestDto.setPrice(new BigDecimal("45.00"))
        requestDto.setStockQuantity(10)

        def responseDto = new StoreOfferResponseDto()
        responseDto.setId(4L)
        responseDto.setPrice(new BigDecimal("45.00"))
        responseDto.setStockQuantity(10)

        when:
        def result = storeOfferService.createOffer(
                seller,
                requestDto
        )

        then:
        result == responseDto

        1 * storeRepository.findByIdAndSellerIdAndActiveTrueAndDeletedFalse(
                2L,
                1L
        ) >> Optional.of(store)

        1 * partRepository.findById(3L) >> Optional.of(part)

        1 * storeOfferRepository.existsByStoreIdAndPartId(
                2L,
                3L
        ) >> false

        1 * storeOfferRepository.save({
            it.store == store
            it.part == part
            it.price == new BigDecimal("45.00")
            it.stockQuantity == 10
            it.active == true
        }) >> { StoreOfferEntity savedOffer ->
            savedOffer.setId(4L)
            savedOffer
        }

        1 * storeOfferMapper.toResponseDto(
                _ as StoreOfferEntity
        ) >> responseDto
    }

    def "should reject stock update by another seller"() {
        given:
        def currentSeller = new UserEntity()
        currentSeller.setId(1L)

        def storeOwner = new UserEntity()
        storeOwner.setId(2L)

        def store = new StoreEntity()
        store.setSeller(storeOwner)

        def offer = new StoreOfferEntity()
        offer.setId(5L)
        offer.setStore(store)
        offer.setActive(true)

        def requestDto = new UpdateStockRequestDto()
        requestDto.setStockQuantity(20)

        when:
        storeOfferService.updateStock(
                currentSeller,
                5L,
                requestDto
        )

        then:
        def exception = thrown(BusinessException)
        exception.message ==
                "Bu təklifi idarə etmək hüququnuz yoxdur"

        1 * storeOfferRepository.findByIdAndDeletedFalse(5L) >>
                Optional.of(offer)

        0 * storeOfferRepository.save(_)
        0 * storeOfferMapper._
    }

    def "should soft delete offer when seller is owner"() {
        given:
        def seller = new UserEntity()
        seller.setId(1L)

        def store = new StoreEntity()
        store.setSeller(seller)

        def offer = new StoreOfferEntity()
        offer.setId(5L)
        offer.setStore(store)
        offer.setActive(true)
        offer.setDeleted(false)

        when:
        storeOfferService.deleteOffer(seller, 5L)

        then:
        1 * storeOfferRepository.findByIdAndDeletedFalse(5L) >>
                Optional.of(offer)

        1 * storeOfferRepository.save({
            it.deleted == true
            it.deletedAt != null
            it.active == false
        }) >> { StoreOfferEntity savedOffer ->
            savedOffer
        }
    }
}