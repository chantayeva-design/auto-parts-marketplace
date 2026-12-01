package com.example.autopartsmarketplace.catalog.service

import com.example.autopartsmarketplace.catalog.dto.CarBrandResponseDto
import com.example.autopartsmarketplace.catalog.entity.CarBrandEntity
import com.example.autopartsmarketplace.catalog.mapper.CarMapper
import com.example.autopartsmarketplace.catalog.repository.CarBrandRepository
import com.example.autopartsmarketplace.catalog.repository.CarModelRepository
import com.example.autopartsmarketplace.catalog.service.impl.CarCatalogServiceImpl
import com.example.autopartsmarketplace.exception.ResourceNotFoundException
import spock.lang.Specification

class CarCatalogServiceSpec extends Specification {

    CarBrandRepository carBrandRepository = Mock()
    CarModelRepository carModelRepository = Mock()
    CarMapper carMapper = Mock()

    CarCatalogService carCatalogService =
            new CarCatalogServiceImpl(
                    carBrandRepository,
                    carModelRepository,
                    carMapper
            )

    def "should return active car brands"() {
        given:
        def brand = new CarBrandEntity()
        brand.setId(1L)
        brand.setName("BMW")

        def responseDto = new CarBrandResponseDto()
        responseDto.setId(1L)
        responseDto.setName("BMW")

        when:
        def result = carCatalogService.getAllBrands()

        then:
        result == [responseDto]

        1 * carBrandRepository.findAllByActiveTrueAndDeletedFalseOrderByNameAsc() >>
                [brand]

        1 * carMapper.toBrandResponseDto(brand) >>
                responseDto
    }

    def "should throw exception when brand does not exist"() {
        when:
        carCatalogService.getModelsByBrandId(99L)

        then:
        def exception = thrown(ResourceNotFoundException)
        exception.message == "Marka tapılmadı"

        1 * carBrandRepository
                .existsByIdAndActiveTrueAndDeletedFalse(99L) >> false
        0 * carModelRepository._
        0 * carMapper._
    }
}