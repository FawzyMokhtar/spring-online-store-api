package com.fm.onlinestore.carts.controllers;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import com.fm.onlinestore.carts.dtos.AddItemToCartRequest;
import com.fm.onlinestore.carts.dtos.CartDto;
import com.fm.onlinestore.carts.dtos.CartItemDto;
import com.fm.onlinestore.carts.dtos.UpdateCartItemRequest;
import com.fm.onlinestore.carts.exceptions.CartNotFoundException;
import com.fm.onlinestore.carts.services.CartService;
import com.fm.onlinestore.common.dtos.ErrorDto;
import com.fm.onlinestore.products.exceptions.ProductNotFoundException;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

@AllArgsConstructor
@RestController
@Tag(name = "Carts", description = "Operations related to shopping carts")
@RequestMapping("/carts")
public class CartController {

    private final CartService cartService;

    @PostMapping
    public ResponseEntity<CartDto> createCart(UriComponentsBuilder uriBuilder) {
        var cartDto = cartService.createCart();

        var location = uriBuilder.path("/carts/{id}").buildAndExpand(cartDto.getId()).toUri();

        return ResponseEntity.created(location).body(cartDto);
    }

    @PostMapping("/{cartId}/items")
    public ResponseEntity<CartItemDto> addCartItem(@PathVariable @NonNull UUID cartId,
            @Valid @RequestBody AddItemToCartRequest request) {
        var cartItemDto = cartService.addItemToCart(cartId, request.getProductId());
        return ResponseEntity.status(HttpStatus.CREATED).body(cartItemDto);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CartDto> getCartById(@PathVariable @NonNull UUID id) {
        var cartDto = cartService.findByIdWithItems(id);

        return ResponseEntity.ok(cartDto);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<CartDto>> getAllCarts() {
        var carts = cartService.findAllWithItems();
        return ResponseEntity.ok(carts);
    }

    @PutMapping("/{cartId}/items/{productId}")
    public ResponseEntity<CartItemDto> updateCartItem(@PathVariable @NonNull UUID cartId,
            @PathVariable @NonNull Long productId,
            @Valid @RequestBody UpdateCartItemRequest request) {

        var cartItemDto = cartService.updateCartItem(cartId, productId, request.getQuantity());
        return ResponseEntity.ok(cartItemDto);
    }

    @DeleteMapping("/{cartId}/items/{productId}")
    public ResponseEntity<CartItemDto> removeCartItem(@PathVariable @NonNull UUID cartId,
            @PathVariable @NonNull Long productId) {

        var cartItemDto = cartService.removeCartItem(cartId, productId);
        return ResponseEntity.ok(cartItemDto);
    }

    @DeleteMapping("/{cartId}")
    public ResponseEntity<CartDto> clearCart(@PathVariable @NonNull UUID cartId) {
        var cartDto = cartService.clearCart(cartId);

        return ResponseEntity.ok(cartDto);
    }

    @ExceptionHandler(CartNotFoundException.class)
    public ResponseEntity<ErrorDto> handleCartNotFoundException(CartNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorDto("Cart not found"));
    }

    @ExceptionHandler(ProductNotFoundException.class)
    public ResponseEntity<ErrorDto> handleProductNotFoundException(ProductNotFoundException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorDto("Product not found in cart"));
    }

}
