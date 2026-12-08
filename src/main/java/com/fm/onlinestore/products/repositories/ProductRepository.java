package com.fm.onlinestore.products.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.fm.onlinestore.products.entities.Product;

public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {

    @EntityGraph(attributePaths = { "category" })
    @Query("SELECT p FROM Product p")
    public List<Product> findAllIncludingCategory();

    @EntityGraph(attributePaths = { "category" })
    @Query("SELECT p FROM Product p WHERE p.category.id = :categoryId")
    public List<Product> findAllByCategoryId(@Param("categoryId") Byte categoryId);

    @EntityGraph(attributePaths = { "category" })
    @Query("SELECT p FROM Product p WHERE p.id = :id")
    public Product findByIdIncludingCategory(@Param("id") Long id);
}
