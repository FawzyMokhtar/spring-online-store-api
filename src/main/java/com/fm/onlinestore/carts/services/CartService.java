package com.fm.onlinestore.carts.services;

import java.util.List;
import java.util.UUID;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fm.onlinestore.carts.dtos.CartDto;
import com.fm.onlinestore.carts.dtos.CartItemDto;
import com.fm.onlinestore.carts.entities.Cart;
import com.fm.onlinestore.carts.exceptions.CartNotFoundException;
import com.fm.onlinestore.products.exceptions.ProductNotFoundException;
import com.fm.onlinestore.carts.mappers.CartItemMapper;
import com.fm.onlinestore.carts.mappers.CartMapper;
import com.fm.onlinestore.carts.repositories.CartRepository;
import com.fm.onlinestore.products.repositories.ProductRepository;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class CartService {
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final CartMapper cartMapper;
    private final CartItemMapper cartItemMapper;

    @Transactional
    public CartDto createCart() {
        var cart = new Cart();

        // Flush so that dateCreated is set before the cart is mapped.
        cartRepository.saveAndFlush(cart);

        return cartMapper.toDto(cart);
    }

    @Transactional
    public CartItemDto addItemToCart(@NonNull UUID cartId, @NonNull Long productId) {
        var cart = cartRepository.findByIdWithItems(cartId).orElse(null);

        if (cart == null) {
            throw new CartNotFoundException();
        }

        var product = productRepository.findById(productId).orElse(null);
        if (product == null) {
            throw new ProductNotFoundException();
        }

        var cartItem = cart.addItem(product);
        cartRepository.save(cart);

        return cartItemMapper.toDto(cartItem);
    }

    @Transactional
    public CartDto findByIdWithItems(@NonNull UUID cartId) {
        var cart = cartRepository.findByIdWithItems(cartId).orElse(null);

        if (cart == null) {
            throw new CartNotFoundException();
        }

        return cartMapper.toDto(cart);
    }

    @Transactional
    public List<CartDto> findAllWithItems() {
        var carts = cartRepository.findAllWithItems();
        return cartMapper.toDto(carts);
    }

    @Transactional
    public CartItemDto updateCartItem(@NonNull UUID cartId, @NonNull Long productId, int quantity) {
        var cart = cartRepository.findByIdWithItems(cartId).orElse(null);

        if (cart == null) {
            throw new CartNotFoundException();
        }

        var cartItem = cart.getItem(productId);
        if (cartItem == null) {
            throw new ProductNotFoundException();
        }

        cartItem.setQuantity(quantity);
        cartRepository.save(cart);

        return cartItemMapper.toDto(cartItem);
    }

    @Transactional
    public CartItemDto removeCartItem(@NonNull UUID cartId, @NonNull Long productId) {
        var cart = cartRepository.findByIdWithItems(cartId).orElse(null);

        if (cart == null) {
            throw new CartNotFoundException();
        }

        var cartItem = cart.getItem(productId);
        if (cartItem == null) {
            throw new ProductNotFoundException();
        }

        cart.removeItem(productId);
        cartRepository.save(cart);

        return cartItemMapper.toDto(cartItem);
    }

    @Transactional
    public CartDto clearCart(@NonNull UUID cartId) {
        var cart = cartRepository.findByIdWithItems(cartId).orElse(null);

        if (cart == null) {
            throw new CartNotFoundException();
        }

        cart.clear();
        cartRepository.save(cart);

        return cartMapper.toDto(cart);
    }

}
