package com.auntyshop.repository;

import com.auntyshop.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    // Get all products in a category (e.g. "CAKE" or "BAG")
    List<Product> findByCategoryIgnoreCase(String category);

    // Search by name (case-insensitive)
    List<Product> findByNameContainingIgnoreCase(String name);
}
