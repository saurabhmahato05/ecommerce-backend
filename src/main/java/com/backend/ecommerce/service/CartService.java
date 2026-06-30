package com.backend.ecommerce.service;

import com.backend.ecommerce.entity.Cart;
import com.backend.ecommerce.entity.CartItem;
import com.backend.ecommerce.entity.Product;
import com.backend.ecommerce.entity.User;
import com.backend.ecommerce.exception.*;
import com.backend.ecommerce.repository.CartRepository;
import com.backend.ecommerce.repository.ProductRepository;
import com.backend.ecommerce.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class CartService {
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;



    public CartService(CartRepository cartRepository, ProductRepository productRepository, UserRepository userRepository) {
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }


    // Add an item to the cart
    public Cart addItem(
            Long userId,
            Long productId,
            Integer quantity) {

        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than 0");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new UserNotFoundException(userId));

        Product product = productRepository.findById(productId)
                .orElseThrow(() ->
                        new ProductNotFoundException(productId));

        if (!product.hasSufficientStock(quantity)) {
            throw new InsufficientStockException();
        }

        Cart cart = cartRepository.findByUser_Id(userId)
                .orElseGet(() -> {
                    Cart newCart = new Cart();
                    newCart.setUser(user);
                    return cartRepository.save(newCart);
                });

        Optional<CartItem> existingItem =
                cart.getCartItems()
                        .stream()
                        .filter(item ->
                                item.getProduct().equals(product))
                        .findFirst();

        if (existingItem.isPresent()) {

            CartItem item = existingItem.get();

            int newQuantity = item.getQuantity() + quantity;

            if (!product.hasSufficientStock(newQuantity)) {
                throw new InsufficientStockException();
            }

            item.updateQuantity(newQuantity);

        } else {

            CartItem cartItem = new CartItem();

            cartItem.setProduct(product);
            cartItem.updateQuantity(quantity);

            cart.addCartItem(cartItem);
        }

        return cartRepository.save(cart);
    }


    // Update the quantity of an item in the cart
    public Cart updateItem(
            Long userId,
            Long productId,
            Integer quantity) {

        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0");
        }

        Cart cart = cartRepository.findByUser_Id(userId)
                .orElseThrow(() ->
                        new CartNotFoundException(userId));

        CartItem cartItem = cart.getCartItems()
                .stream()
                .filter(item -> item.getProduct().getId().equals(productId))
                .findFirst()
                .orElseThrow(() ->
                        new CartItemNotFoundException(productId));

        Product product = cartItem.getProduct();

        if (!product.hasSufficientStock(quantity)) {
            throw new InsufficientStockException();
        }

        cartItem.updateQuantity(quantity);

        return cartRepository.save(cart);
    }

    // remove an item from the cart
    public Cart removeItem(
            Long userId,
            Long productId) {

        Cart cart = cartRepository.findByUser_Id(userId)
                .orElseThrow(() ->
                        new CartNotFoundException(userId));

        CartItem cartItem = cart.getCartItems()
                .stream()
                .filter(item -> item.getProduct().getId().equals(productId))
                .findFirst()
                .orElseThrow(() ->
                        new CartItemNotFoundException(productId));

        cart.removeCartItem(cartItem);

        return cartRepository.save(cart);
    }


    // get the cart for a user
    public Cart getCart(Long userId) {

        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("Invalid user id");
        }

        return cartRepository.findByUser_Id(userId)
                .orElseThrow(() ->
                        new CartNotFoundException(userId));
    }


    // clear the cart
    public void clearCart(Long userId) {

        Cart cart = cartRepository.findByUser_Id(userId)
                .orElseThrow(() ->
                        new CartNotFoundException(userId));

        cart.clearCart();

        cartRepository.save(cart);
    }

}
