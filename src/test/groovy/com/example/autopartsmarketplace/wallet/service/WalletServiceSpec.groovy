package com.example.autopartsmarketplace.wallet.service

import com.example.autopartsmarketplace.enums.WalletTransactionType
import com.example.autopartsmarketplace.exception.BusinessException
import com.example.autopartsmarketplace.order.entity.CustomerOrderEntity
import com.example.autopartsmarketplace.user.entity.UserEntity
import com.example.autopartsmarketplace.wallet.dto.TopUpWalletRequestDto
import com.example.autopartsmarketplace.wallet.dto.WalletResponseDto
import com.example.autopartsmarketplace.wallet.entity.WalletEntity
import com.example.autopartsmarketplace.wallet.mapper.WalletMapper
import com.example.autopartsmarketplace.wallet.repository.WalletRepository
import com.example.autopartsmarketplace.wallet.repository.WalletTransactionRepository
import com.example.autopartsmarketplace.wallet.service.impl.WalletServiceImpl
import spock.lang.Specification

import java.math.BigDecimal
import java.util.Optional

class WalletServiceSpec extends Specification {

    WalletRepository walletRepository = Mock()
    WalletTransactionRepository transactionRepository = Mock()
    WalletMapper walletMapper = Mock()

    WalletService walletService = new WalletServiceImpl(
            walletRepository,
            transactionRepository,
            walletMapper
    )

    def "should top up wallet and save transaction"() {
        given:
        def user = new UserEntity()
        user.setId(1L)

        def wallet = new WalletEntity()
        wallet.setId(1L)
        wallet.setUser(user)
        wallet.setBalance(new BigDecimal("100.00"))

        def requestDto = new TopUpWalletRequestDto()
        requestDto.setAmount(new BigDecimal("50.00"))

        def responseDto = new WalletResponseDto()
        responseDto.setWalletId(1L)
        responseDto.setBalance(new BigDecimal("150.00"))

        walletRepository.findByUserIdAndDeletedFalse(1L) >>
                Optional.of(wallet)

        walletMapper.toWalletResponseDto(wallet) >> responseDto

        when:
        def result = walletService.topUp(user, requestDto)

        then:
        result == responseDto
        wallet.balance == new BigDecimal("150.00")

        1 * walletRepository.save(wallet)

        1 * transactionRepository.save({
            it.wallet == wallet
            it.transactionType == WalletTransactionType.TOP_UP
            it.amount == new BigDecimal("50.00")
            it.balanceBefore == new BigDecimal("100.00")
            it.balanceAfter == new BigDecimal("150.00")
        })
    }

    def "should throw exception when balance is not enough for order"() {
        given:
        def user = new UserEntity()
        user.setId(1L)

        def wallet = new WalletEntity()
        wallet.setId(1L)
        wallet.setUser(user)
        wallet.setBalance(new BigDecimal("50.00"))

        def order = new CustomerOrderEntity()
        order.setId(1L)

        walletRepository.findByUserIdForUpdate(1L) >>
                Optional.of(wallet)

        when:
        walletService.chargeForOrder(
                user,
                order,
                new BigDecimal("90.00")
        )

        then:
        def exception = thrown(BusinessException)

        exception.message ==
                "Balans sifarişi ödəmək üçün kifayət deyil"

        0 * walletRepository.save(_)
        0 * transactionRepository.save(_)
    }
}