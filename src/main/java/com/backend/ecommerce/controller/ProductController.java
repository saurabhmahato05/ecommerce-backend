package com.backend.ecommerce.controller;

import com.backend.ecommerce.dto.request.CreateProductRequest;
import com.backend.ecommerce.dto.request.UpdateProductRequest;
import com.backend.ecommerce.dto.response.ProductResponse;
import com.backend.ecommerce.entity.Product;
import com.backend.ecommerce.mapper.ProductMapper;
import com.backend.ecommerce.service.ProductService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;
    private final ProductMapper productMapper;

    public ProductController(ProductService productService,
                             ProductMapper productMapper) {
        this.productService = productService;
        this.productMapper = productMapper;
    }

    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(
            @RequestBody CreateProductRequest request) {

        Product product = productService.createProduct(
                request.getName(),
                request.getPrice(),
                request.getStockQuantity(),
                request.getCategoryId());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(productMapper.toResponse(product));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProductById(
            @PathVariable Long id) {

        Product product = productService.getProductById(id);

        return ResponseEntity.ok(
                productMapper.toResponse(product));
    }



    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> updateProduct(
            @PathVariable Long id,
            @RequestBody UpdateProductRequest request) {

        Product product = productService.updateProduct(
                id,
                request.getName(),
                request.getPrice(),
                request.getStockQuantity());

        return ResponseEntity.ok(
                productMapper.toResponse(product));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(
            @PathVariable Long id) {

        productService.deleteProduct(id);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/available")
    public ResponseEntity<List<ProductResponse>> getAvailableProducts() {

        List<Product> products =
                productService.getAvailableProducts();

        return ResponseEntity.ok(
                productMapper.toResponseList(products));
    }

    @GetMapping("/search")
    public ResponseEntity<List<ProductResponse>> searchByName(
            @RequestParam String keyword) {

        List<Product> products =
                productService.searchByName(keyword);

        return ResponseEntity.ok(
                productMapper.toResponseList(products));
    }

    @GetMapping("/category")
    public ResponseEntity<List<ProductResponse>> filterByCategory(
            @RequestParam String category) {

        List<Product> products =
                productService.filterByCategory(category);

        return ResponseEntity.ok(
                productMapper.toResponseList(products));
    }

    @GetMapping("/price")
    public ResponseEntity<List<ProductResponse>> filterByPriceRange(
            @RequestParam BigDecimal min,
            @RequestParam BigDecimal max) {

        List<Product> products =
                productService.filterByPriceRange(min, max);

        return ResponseEntity.ok(
                productMapper.toResponseList(products));
    }

    @GetMapping("/category-price")
    public ResponseEntity<List<ProductResponse>>
    searchAvailableProductsByCategoryAndPrice(
            @RequestParam Long categoryId,
            @RequestParam BigDecimal min,
            @RequestParam BigDecimal max) {

        List<Product> products =
                productService.searchAvailableProductsByCategoryAndPrice(
                        categoryId,
                        min,
                        max);

        return ResponseEntity.ok(
                productMapper.toResponseList(products));
    }

    @GetMapping
    public ResponseEntity<List<ProductResponse>> getProducts(

            @RequestParam(required = false)
            String sortBy,

            @RequestParam(defaultValue = "asc")
            String direction
    ) {

        List<Product> products;

        if (sortBy == null || sortBy.isBlank()) {
            products = productService.getAllProducts();
        } else {
            products = productService.getAllProducts(
                    sortBy,
                    direction);
        }

        List<ProductResponse> responses =
                productMapper.toResponseList(products);

        return ResponseEntity.ok(responses);
    }
}