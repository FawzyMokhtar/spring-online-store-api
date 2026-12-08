package com.fm.onlinestore.carts.dtos;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import lombok.Data;

@Data
public class CartDto {
    private UUID id;
    private LocalDate dateCreated;
    private BigDecimal totalPrice = BigDecimal.ZERO;
    private List<CartItemDto> items = new ArrayList<>();
}
