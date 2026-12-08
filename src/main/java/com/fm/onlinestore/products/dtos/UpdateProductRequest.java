package com.fm.onlinestore.products.dtos;

import java.math.BigDecimal;

import org.springframework.lang.NonNull;

import lombok.Data;

@Data
public class UpdateProductRequest {
    private String name;
    private String description;
    private BigDecimal price;
    private @NonNull Byte categoryId;
}
