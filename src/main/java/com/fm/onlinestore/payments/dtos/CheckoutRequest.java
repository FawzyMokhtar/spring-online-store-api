package com.fm.onlinestore.payments.dtos;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CheckoutRequest {
    @NotNull(message = "Order ID must not be null")
    private Long orderId;
}
