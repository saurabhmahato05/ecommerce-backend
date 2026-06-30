package com.backend.ecommerce.exception;

public class CartItemNotFoundException extends RuntimeException {

    public CartItemNotFoundException(Long productId) {
        super("Product with id " + productId + " not found in cart");
    }
}