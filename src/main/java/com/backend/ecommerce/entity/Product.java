package com.backend.ecommerce.entity;

import jakarta.persistence.*;
import org.hibernate.Hibernate;

import java.math.BigDecimal;
import java.util.*;


@Entity
@Table(name = "products")
public class Product {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private BigDecimal price;
    private Integer stockQuantity;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> orderItems;

    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CartItem> cartItems;


    public Product() {

    }

    public Product(String name,
                   BigDecimal price,
                   Integer stockQuantity,
                   Category category) {

        if(name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be blank");
        }


        if(price == null || price.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("Price must be positive");



        if(stockQuantity == null || stockQuantity < 0) {
            throw new IllegalArgumentException("stockQuantity must be provided, and it cannot be less than 0");
        }


        if(category == null) {
            throw new IllegalArgumentException("Category cannot be null");
        }


        this.name = name;
        this.price = price;
        this.stockQuantity = stockQuantity;
        this.category = category;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(Integer stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Product other = (Product) o;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }


    @Override
    public String toString() {
        return "Product{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", price=" + price +
                ", stockQuantity=" + stockQuantity +
                '}';
    }

    public boolean hasSufficientStock(Integer requestedQuantity) {
        if(requestedQuantity <= 0) {
            throw new IllegalArgumentException("requestedQuantity must be greater than 0");
        }


        int res = stockQuantity - requestedQuantity;

        return res >= 0;
    }

    public void reduceStock(Integer quantity) {
        if(quantity <= 0) {
            throw new IllegalArgumentException("quantity must be greater than 0");
        }

        if(stockQuantity < quantity) {
            throw new IllegalArgumentException("stockQuantity must be greater than or equal to quantity");
        }

        stockQuantity -= quantity;
    }

    public void increaseStock(Integer quantity) {
        if(quantity <= 0) {
            throw new IllegalArgumentException("quantity must be greater than 0");
        }

        stockQuantity += quantity;
    }
}
