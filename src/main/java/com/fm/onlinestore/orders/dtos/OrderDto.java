package com.fm.onlinestore.orders.dtos;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

@Data
public class OrderDto {
    private Long id;
    private BigDecimal total;
    private String status;
    private LocalDateTime createdAt;
    private OrderUserDto user;
    private List<OrderItemDto> items;
}
