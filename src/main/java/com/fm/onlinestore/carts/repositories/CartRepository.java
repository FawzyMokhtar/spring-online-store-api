package com.fm.onlinestore.carts.repositories;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.fm.onlinestore.carts.entities.Cart;

public interface CartRepository extends JpaRepository<Cart, UUID> {
    @EntityGraph(attributePaths = "items.product")
    @Query("SELECT c FROM Cart c WHERE c.id = :id")
    Optional<Cart> findByIdWithItems(@Param("id") UUID id);

    @EntityGraph(attributePaths = "items.product")
    @Query("SELECT c FROM Cart c")
    List<Cart> findAllWithItems();
}
