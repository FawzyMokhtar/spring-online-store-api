package com.fm.onlinestore.orders.dtos;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateOrderRequest {
    @NotNull(message = "Cart ID must not be null")
    private UUID cartId;
}
