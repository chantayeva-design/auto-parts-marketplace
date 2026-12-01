package com.example.autopartsmarketplace.cart.service.impl;

import com.example.autopartsmarketplace.cart.dto.AddCartItemRequestDto;
import com.example.autopartsmarketplace.cart.dto.CartItemResponseDto;
import com.example.autopartsmarketplace.cart.dto.CartResponseDto;
import com.example.autopartsmarketplace.cart.dto.UpdateCartItemQuantityRequestDto;
import com.example.autopartsmarketplace.cart.entity.CartItemEntity;
import com.example.autopartsmarketplace.cart.mapper.CartMapper;
import com.example.autopartsmarketplace.cart.repository.CartItemRepository;
import com.example.autopartsmarketplace.cart.service.CartService;
import com.example.autopartsmarketplace.exception.BusinessException;
import com.example.autopartsmarketplace.exception.ResourceNotFoundException;
import com.example.autopartsmarketplace.store.entity.StoreOfferEntity;
import com.example.autopartsmarketplace.store.repository.StoreOfferRepository;
import com.example.autopartsmarketplace.user.entity.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartItemRepository cartItemRepository;
    private final StoreOfferRepository storeOfferRepository;
    private final CartMapper cartMapper;

    @Override
    @Transactional
    public CartResponseDto addItem(
            UserEntity userEntity,
            AddCartItemRequestDto requestDto
    ) {
        StoreOfferEntity storeOfferEntity = getActiveOffer(
                requestDto.getStoreOfferId()
        );

        CartItemEntity cartItemEntity = cartItemRepository
                .findByUserIdAndStoreOfferId(
                        userEntity.getId(),
                        storeOfferEntity.getId()
                )
                .orElseGet(CartItemEntity::new);

        boolean itemWasDeleted = Boolean.TRUE.equals(
                cartItemEntity.getDeleted()
        );

        int currentQuantity = itemWasDeleted
                || cartItemEntity.getQuantity() == null
                ? 0
                : cartItemEntity.getQuantity();

        int newQuantity = currentQuantity + requestDto.getQuantity();

        validateStock(storeOfferEntity, newQuantity);

        if (itemWasDeleted) {
            cartItemEntity.restore();
        }

        cartItemEntity.setUser(userEntity);
        cartItemEntity.setStoreOffer(storeOfferEntity);
        cartItemEntity.setQuantity(newQuantity);

        cartItemRepository.save(cartItemEntity);

        return getCart(userEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public CartResponseDto getCart(UserEntity userEntity) {
        List<CartItemResponseDto> itemResponseDtos =
                cartItemRepository.findAllByUserIdAndDeletedFalse(
                                userEntity.getId()
                        )
                        .stream()
                        .map(cartMapper::toResponseDto)
                        .peek(this::setItemTotal)
                        .toList();

        BigDecimal totalPrice = itemResponseDtos.stream()
                .map(CartItemResponseDto::getItemTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        CartResponseDto responseDto = new CartResponseDto();
        responseDto.setItems(itemResponseDtos);
        responseDto.setTotalPrice(totalPrice);

        return responseDto;
    }

    @Override
    @Transactional
    public CartResponseDto updateItemQuantity(
            UserEntity userEntity,
            Long cartItemId,
            UpdateCartItemQuantityRequestDto requestDto
    ) {
        CartItemEntity cartItemEntity = getUserCartItem(
                userEntity.getId(),
                cartItemId
        );

        validateStock(
                cartItemEntity.getStoreOffer(),
                requestDto.getQuantity()
        );

        cartItemEntity.setQuantity(requestDto.getQuantity());

        return getCart(userEntity);
    }

    @Override
    @Transactional
    public void deleteItem(
            UserEntity userEntity,
            Long cartItemId
    ) {
        CartItemEntity cartItemEntity = getUserCartItem(
                userEntity.getId(),
                cartItemId
        );

        cartItemEntity.markDeleted();

        cartItemRepository.save(cartItemEntity);
    }

    private StoreOfferEntity getActiveOffer(Long storeOfferId) {
        StoreOfferEntity storeOfferEntity = storeOfferRepository
                .findById(storeOfferId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Mağaza təklifi tapılmadı"
                ));

        if (!storeOfferEntity.getActive()) {
            throw new BusinessException(
                    "Bu mağaza təklifi aktiv deyil"
            );
        }

        return storeOfferEntity;
    }

    private CartItemEntity getUserCartItem(
            Long userId,
            Long cartItemId
    ) {
        return cartItemRepository.findByIdAndUserIdAndDeletedFalse(cartItemId, userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Səbət elementi tapılmadı"
                ));
    }

    private void validateStock(
            StoreOfferEntity storeOfferEntity,
            Integer quantity
    ) {
        if (storeOfferEntity.getStockQuantity() < quantity) {
            throw new BusinessException(
                    "Stokda kifayət qədər məhsul yoxdur"
            );
        }
    }

    private void setItemTotal(
            CartItemResponseDto responseDto
    ) {
        BigDecimal itemTotal = responseDto.getPrice()
                .multiply(BigDecimal.valueOf(responseDto.getQuantity()));

        responseDto.setItemTotal(itemTotal);
    }
}
