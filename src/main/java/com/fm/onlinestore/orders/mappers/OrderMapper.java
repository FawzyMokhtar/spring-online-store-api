package com.fm.onlinestore.orders.mappers;

import java.util.List;
import org.mapstruct.Mapper;

import com.fm.onlinestore.orders.dtos.OrderDto;
import com.fm.onlinestore.orders.entities.Order;

@Mapper(componentModel = "spring")
public interface OrderMapper {
    OrderDto toDto(Order order);

    List<OrderDto> toDto(List<Order> orders);
}
