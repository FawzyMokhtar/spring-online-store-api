package com.fm.onlinestore.products.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import com.fm.onlinestore.products.dtos.CreateProductRequest;
import com.fm.onlinestore.products.dtos.ProductDto;
import com.fm.onlinestore.products.dtos.UpdateProductRequest;
import com.fm.onlinestore.products.entities.Product;
import com.fm.onlinestore.products.mappers.ProductMapper;
import com.fm.onlinestore.products.repositories.CategoryRepository;
import com.fm.onlinestore.products.repositories.ProductRepository;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

@AllArgsConstructor
@RestController
@Tag(name = "Products", description = "Operations related to products")
@RequestMapping("/products")
public class ProductController {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional // Keeps the category managed while the product is persisted.
    public ResponseEntity<ProductDto> createProduct(@Valid @RequestBody @NonNull CreateProductRequest request,
            UriComponentsBuilder uriBuilder) {

        var product = productMapper.toEntity(request);
        var category = categoryRepository.findById(request.getCategoryId()).orElse(null);

        if (product == null) {
            return ResponseEntity.badRequest().build();
        } else if (category == null) {
            return ResponseEntity.badRequest().build();
        }
        product.setCategory(category);
        productRepository.save(product);

        var productDto = productMapper.toDto(product);
        var location = uriBuilder.path("/products/{id}").buildAndExpand(product.getId()).toUri();

        return ResponseEntity.created(location).body(productDto);
    }

    // @GetMapping
    // public List<ProductDto> getProducts(@RequestParam(required = false) Byte
    // categoryId) {
    // Specification<Product> spec = (root, query, cb) -> cb.conjunction();

    // if (categoryId != null) {
    // spec = spec.and(ProductSpec.belongsToCategoryId(categoryId));
    // }

    // var products = productRepository.findAll(spec);
    // return products.stream().map(productMapper::toDto).toList();
    // }

    @GetMapping
    public List<ProductDto> getProducts(@RequestParam(required = false) Byte categoryId) {
        List<Product> products;

        if (categoryId != null) {
            products = productRepository.findAllByCategoryId(categoryId);
        } else {
            products = productRepository.findAllIncludingCategory();
        }

        return products.stream().map(productMapper::toDto).toList();
    }

    // @GetMapping("/{id}")
    // public ResponseEntity<ProductDto> getProductById(@PathVariable @NonNull Long
    // id) {
    // var product = productRepository.findById(id).orElse(null);

    // if (product == null) {
    // return ResponseEntity.notFound().build();
    // }

    // return ResponseEntity.ok(productMapper.toDto(product));
    // }

    @GetMapping("/{id}")
    public ResponseEntity<ProductDto> getProductById(@PathVariable @NonNull Long id) {
        var product = productRepository.findByIdIncludingCategory(id);

        if (product == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(productMapper.toDto(product));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductDto> updateProduct(@PathVariable @NonNull Long id,
            @Valid @RequestBody UpdateProductRequest request) {

        var product = productRepository.findById(id).orElse(null);
        var category = categoryRepository.findById(request.getCategoryId()).orElse(null);

        if (product == null) {
            return ResponseEntity.notFound().build();
        } else if (category == null) {
            return ResponseEntity.badRequest().build();
        }

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setCategory(category);
        productRepository.save(product);

        var productDto = productMapper.toDto(product);
        return ResponseEntity.ok(productDto);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductDto> deleteProduct(@PathVariable @NonNull Long id) {
        var product = productRepository.findById(id).orElse(null);

        if (product == null) {
            return ResponseEntity.notFound().build();
        }

        productRepository.delete(product);
        var productDto = productMapper.toDto(product);
        return ResponseEntity.ok(productDto);
    }

}
