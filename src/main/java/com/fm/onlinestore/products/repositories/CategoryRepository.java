package com.fm.onlinestore.products.repositories;

import com.fm.onlinestore.products.entities.Category;
import org.springframework.data.repository.CrudRepository;

public interface CategoryRepository extends CrudRepository<Category, Byte> {
}