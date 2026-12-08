package com.fm.onlinestore.orders.dtos;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class OrderItemDto {
    private Long id;
    private Integer quantity;
    private BigDecimal price;
    private BigDecimal total;
    private OrderItemProductDto product;
}
