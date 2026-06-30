package com.backend.ecommerce.repository;

import com.backend.ecommerce.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    // Find products whose name contains a specific string, ignoring case sensitivity
    List<Product> findByNameContainingIgnoreCase(String name);


    // Find products where the stock quantity is strictly greater than a threshold
    List<Product> findByStockQuantityGreaterThan(Integer quantity);

    // Find products by the name of their associated Category (Relationship traversal)
    List<Product> findByCategoryName(String categoryName);



    // Find products by category ID, stock quantity, and price range
    List<Product> findByCategoryIdAndStockQuantityGreaterThanAndPriceBetween(
            Long categoryId,
            Integer stockQuantity,
            BigDecimal minPrice,
            BigDecimal maxPrice);


    // Find products by price range and stock quantity
    List<Product> findByPriceBetweenAndStockQuantityGreaterThan(
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Integer stockQuantity);


}


