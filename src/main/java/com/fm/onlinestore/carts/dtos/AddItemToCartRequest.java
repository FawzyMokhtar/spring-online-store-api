package com.fm.onlinestore.carts.dtos;

import org.springframework.lang.NonNull;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AddItemToCartRequest {
    @NotNull(message = "Product ID must not be null")
    private @NonNull Long productId;
}
