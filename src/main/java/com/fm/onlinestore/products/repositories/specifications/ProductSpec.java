package com.fm.onlinestore.products.repositories.specifications;

import org.springframework.data.jpa.domain.Specification;

import com.fm.onlinestore.products.entities.Product;

public class ProductSpec {
    public static Specification<Product> belongsToCategoryId(Byte categoryId) {
        return (root, query, cb) -> cb.equal(root.get("category").get("id"), categoryId);
    }
}
