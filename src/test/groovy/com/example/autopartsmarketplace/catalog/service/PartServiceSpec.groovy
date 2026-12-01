package com.example.autopartsmarketplace.catalog.service

import com.example.autopartsmarketplace.catalog.dto.PartResponseDto
import com.example.autopartsmarketplace.catalog.entity.PartEntity
import com.example.autopartsmarketplace.catalog.mapper.PartMapper
import com.example.autopartsmarketplace.catalog.repository.CarModelRepository
import com.example.autopartsmarketplace.catalog.repository.PartRepository
import com.example.autopartsmarketplace.catalog.service.impl.PartServiceImpl
import com.example.autopartsmarketplace.enums.PartCategory
import com.example.autopartsmarketplace.exception.ResourceNotFoundException
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import spock.lang.Specification

class PartServiceSpec extends Specification {

    PartRepository partRepository = Mock()
    CarModelRepository carModelRepository = Mock()
    PartMapper partMapper = Mock()

    PartService partService = new PartServiceImpl(
            partRepository,
            carModelRepository,
            partMapper
    )

    def "should throw exception when car model does not exist"() {
        when:
        partService.getPartsByCarModel(
                99L,
                null,
                0,
                10
        )

        then:
        def exception = thrown(ResourceNotFoundException)
        exception.message == "Avtomobil modeli tapılmadı"

        1 * carModelRepository
                .existsByIdAndActiveTrueAndDeletedFalse(99L) >> false
        0 * partRepository._
    }

    def "should return paginated parts without category filter"() {
        given:
        def part = new PartEntity()
        part.setId(1L)
        part.setName("Mühərrik yağı 5W-30")
        part.setCategory(PartCategory.OIL)

        def responseDto = new PartResponseDto()
        responseDto.setId(1L)
        responseDto.setName("Mühərrik yağı 5W-30")
        responseDto.setCategory(PartCategory.OIL)

        def pageable = PageRequest.of(0, 2)
        def partsPage = new PageImpl<>(
                [part],
                pageable,
                3
        )

        when:
        def result = partService.getPartsByCarModel(
                2L,
                null,
                0,
                2
        )

        then:
        result.content == [responseDto]
        result.page == 0
        result.size == 2
        result.totalElements == 3
        result.totalPages == 2
        result.hasNext == true

        1 * carModelRepository
                .existsByIdAndActiveTrueAndDeletedFalse(2L) >> true

        1 * partRepository
                .findDistinctByCompatibleModelsIdAndActiveTrueAndDeletedFalse(
                        2L,
                        _
                ) >> partsPage

        1 * partMapper.toResponseDto(part) >> responseDto
    }

    def "should return all part categories"() {
        when:
        def result = partService.getAllCategories()

        then:
        result == PartCategory.values()
    }
}