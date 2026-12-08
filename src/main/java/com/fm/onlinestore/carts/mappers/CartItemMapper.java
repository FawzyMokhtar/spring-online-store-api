package com.fm.onlinestore.carts.mappers;

import org.mapstruct.Mapper;

import com.fm.onlinestore.carts.dtos.CartItemDto;
import com.fm.onlinestore.carts.entities.CartItem;

@Mapper(componentModel = "spring")
public interface CartItemMapper {
    CartItemDto toDto(CartItem cartItem);
}
