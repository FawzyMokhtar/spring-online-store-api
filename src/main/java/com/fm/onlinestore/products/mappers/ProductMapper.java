package com.fm.onlinestore.products.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.fm.onlinestore.products.dtos.CreateProductRequest;
import com.fm.onlinestore.products.dtos.ProductDto;
import com.fm.onlinestore.products.entities.Product;

@Mapper(componentModel = "spring")
public interface ProductMapper {
    @Mapping(target = "categoryId", source = "category.id")
    ProductDto toDto(Product product);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "category", ignore = true)
    Product toEntity(CreateProductRequest request);
}
