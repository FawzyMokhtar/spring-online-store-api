package com.fm.onlinestore.carts.dtos;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class CartProductDto {
    private Long id;
    private String name;
    private BigDecimal price;
}
