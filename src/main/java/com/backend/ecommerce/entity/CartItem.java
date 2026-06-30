package com.backend.ecommerce.entity;

import jakarta.persistence.*;

import java.util.Objects;


@Entity
@Table(name = "cart_items")
public class CartItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;

    private Integer quantity;


    @ManyToOne
    @JoinColumn(name = "cart_id")
    private Cart cart;

    public CartItem(Product product, Integer quantity) {


        this.product = product;

        if(quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be provided, and it cannot be less than or equal to 0");
        }
        else this.quantity = quantity;
    }

    public CartItem() {

    }

    public Long getId() {
        return id;
    }


    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public Integer getQuantity() {
        return quantity;
    }




    public Cart getCart() {
        return cart;
    }

    public void setCart(Cart cart) {
        this.cart = cart;
    }

    @Override
    public String toString() {
        return "CartItem{" +
                "id=" + id +
                ", product=" + product.getId() +
                ", quantity=" + quantity +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CartItem other = (CartItem) o;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    public void increaseQuantity(Integer quantity) {

        if(quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be positive");
        }

        this.quantity += quantity;
    }

    public void decreaseQuantity(Integer quantity) {
        if (quantity == null) {
            throw new IllegalArgumentException("quantity must not be null");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity to decrease must be greater than 0");
        }

        if (this.quantity - quantity <= 0) {
            throw new IllegalArgumentException("Resulting quantity must be greater than 0. To remove the item, call Cart.removeCartItem(cartItem)");
        }

        this.quantity -= quantity;
    }

    public void updateQuantity(Integer quantity) {

        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0");
        }

        this.quantity = quantity;
    }

}

