package com.fm.onlinestore.carts.mappers;

import java.util.List;
import org.mapstruct.Mapper;

import com.fm.onlinestore.carts.dtos.CartDto;
import com.fm.onlinestore.carts.entities.Cart;

@Mapper(componentModel = "spring")
public interface CartMapper {
    CartDto toDto(Cart cart);

    List<CartDto> toDto(List<Cart> carts);
}
