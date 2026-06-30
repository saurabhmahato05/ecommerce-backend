package com.backend.ecommerce.service;
import com.backend.ecommerce.entity.Category;
import com.backend.ecommerce.entity.Product;
import com.backend.ecommerce.exception.CategoryNotFoundException;
import com.backend.ecommerce.exception.ProductNotFoundException;
import com.backend.ecommerce.repository.CategoryRepository;
import com.backend.ecommerce.repository.ProductRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

import java.util.List;
import java.util.Objects;


@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;


    public ProductService(ProductRepository productRepository,
                          CategoryRepository categoryRepository
                          ) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;

    }

    // Create a new product with the specified details and associate it with an existing category
    public Product createProduct(
            String name,
            BigDecimal price,
            Integer stockQuantity,
            Long categoryId
    ) {

        Category category = categoryRepository
                .findById(categoryId)
                .orElseThrow(() ->
                        new CategoryNotFoundException(categoryId));

        Product product = new Product(
                name,
                price,
                stockQuantity,
                category
        );

        return productRepository.save(product);
    }


    // Retrieve a product by its ID
    public Product getProductById(Long productId) {

        return productRepository.findById(productId)
                .orElseThrow(() ->
                        new ProductNotFoundException(productId));

    }


    // Retrieve all products
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }


    // Update an existing product with the specified details
    public Product updateProduct(
            Long productId,
            String name,
            BigDecimal price,
            Integer stockQuantity
    ) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() ->
                        new ProductNotFoundException(productId));

        if (name != null && !name.isBlank()) {
            product.setName(name);
        }

        if (price != null && price.compareTo(BigDecimal.ZERO) > 0) {
            product.setPrice(price);
        }

        if (stockQuantity != null && stockQuantity >= 0) {
            product.setStockQuantity(stockQuantity);
        }


        return productRepository.save(product);
    }


    // Delete a product by its ID
    public void deleteProduct(Long productId) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() ->
                        new ProductNotFoundException(productId));

        productRepository.delete(product);
    }


    // Search for products by name
    public List<Product> searchByName(String keyword) {


        return productRepository.findByNameContainingIgnoreCase(keyword);
    }


    // Filter products by category
    public List<Product> filterByCategory(String categoryName) {
        return productRepository.findByCategoryName(categoryName);
    }


    // Retrieve products with stock quantity greater than 0
    public List<Product> getAvailableProducts() {
        return productRepository.findByStockQuantityGreaterThan(0);
    }




    // Search for products by category ID, stock quantity, and price range
    public List<Product> searchAvailableProductsByCategoryAndPrice(
            Long categoryId,
            BigDecimal minPrice,
            BigDecimal maxPrice) {

        return productRepository
                .findByCategoryIdAndStockQuantityGreaterThanAndPriceBetween(
                        categoryId,
                        0,
                        minPrice,
                        maxPrice);
    }


    // Filter products by price range
    public List<Product> filterByPriceRange(
            BigDecimal minPrice,
            BigDecimal maxPrice) {

        Objects.requireNonNull(minPrice, "Minimum price cannot be null");
        Objects.requireNonNull(maxPrice, "Maximum price cannot be null");

        if (minPrice.signum() < 0 || maxPrice.signum() < 0) {
            throw new IllegalArgumentException(
                    "Prices cannot be negative");
        }

        if (minPrice.compareTo(maxPrice) > 0) {
            throw new IllegalArgumentException(
                    "Minimum price cannot be greater than maximum price");
        }

        return productRepository
                .findByPriceBetweenAndStockQuantityGreaterThan(
                        minPrice,
                        maxPrice,
                        0);
    }

    public List<Product> getAllProducts(
            String sortBy,
            String direction) {

        Sort.Direction sortDirection =
                Sort.Direction.fromString(direction);

        Sort sort = Sort.by(sortDirection, sortBy);

        return productRepository.findAll(sort);
    }

}
