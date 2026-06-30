package com.backend.ecommerce.entity;

import jakarta.persistence.*;
import org.hibernate.Hibernate;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


@Entity
@Table(name = "categories")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @OneToMany(mappedBy = "category", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Product> products = new ArrayList<>();

    public Category(String name) {

        if(name == null || name.isBlank()) {
            throw new IllegalArgumentException("Category name must be provided, and it cannot be blank");
        }
        this.name = name;
    }

    public Category() {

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

    public List<Product> getProducts() {
        return products;
    }

    public void addProduct(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("product must not be null");
        }

        // Already present -> nothing to do
        if (products.contains(product)) {
            // ensure owning side is consistent
            if (product.getCategory() != this) {
                product.setCategory(this);
            }
            return;
        }

        // Detach from previous category if necessary
        Category previous = product.getCategory();
        if (previous != null && previous != this) {
            previous.getProducts().remove(product);
        }

        products.add(product);
        product.setCategory(this); // keep owning side in sync (important for JPA)
    }

    public void removeProduct(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("product must not be null");
        }

        if (!products.remove(product)) {
            return; // not present -> nothing to do
        }

        // Only clear the owning side if it still points to this category
        if (product.getCategory() == this) {
            product.setCategory(null);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Category other = (Category) o;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }


    @Override
    public String toString() {
        return "Category{" +
                "id=" + id +
                ", name='" + name + '\'' +
                '}';
    }
}

