package com.backend.ecommerce.entity;

import com.backend.ecommerce.entity.enums.OrderStatus;
import jakarta.persistence.*;


import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


@Entity
@Table(name = "carts")
public class Cart {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false)
    private User user;

    // used list because I'll be working with JPA/Hibernate later
    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CartItem> cartItems = new ArrayList<>();

    public Cart(User users) {
        this.user = users;
    }

    public Cart() {

    }

    public Long getId() {
        return id;
    }


    public User getUser() {
        return user;
    }

    public void setUser(User users) {
        this.user = users;
    }

    public List<CartItem> getCartItems() {
        return Collections.unmodifiableList(cartItems);
    }


    public void clearCart() {
        // Detach each item from this cart first (avoid ConcurrentModification)
        for (CartItem item : new ArrayList<>(cartItems)) {
            item.setCart(null);
        }
        cartItems.clear();
    }

    @Override
    public String toString() {
        return "Cart{" +
                "id=" + id +
                ", user=" + user.getId() +
                ", cartItems=" + cartItems.size() +
                '}';
    }



    public BigDecimal calculateTotal() {
        BigDecimal total = BigDecimal.ZERO;

        for (CartItem currentItem : cartItems) {
            total = total.add(currentItem.getProduct().getPrice().multiply(BigDecimal.valueOf(currentItem.getQuantity())));
        }

        return total;
    }

    public Order placeOrder() {
        if(cartItems.isEmpty())
            throw new IllegalArgumentException("Cannot place order with empty cart");

        BigDecimal total = BigDecimal.ZERO;

        List<OrderItem> orderItems = new ArrayList<>();

        for(CartItem currentItem : cartItems) {
            OrderItem orderItem = new OrderItem(currentItem.getProduct(), currentItem.getQuantity(), currentItem.getProduct().getPrice());
            orderItems.add(orderItem);
            total = total.add(orderItem.getProduct().getPrice().multiply(BigDecimal.valueOf(orderItem.getQuantity())));

            orderItem.getProduct().reduceStock(orderItem.getQuantity());
        }

        cartItems.clear();

        return new Order(user, total, OrderStatus.PENDING);
    }

    public void addCartItem(CartItem cartItem) {
        cartItems.add(cartItem);
        cartItem.setCart(this);
    }

    public void removeCartItem(CartItem cartItem) {
        if (cartItem == null) {
            throw new IllegalArgumentException("cartItem must not be null");
        }

        // Remove from the collection; if not present, nothing to do
        if (cartItems.remove(cartItem)) {
            // Keep the owning side consistent
            if (cartItem.getCart() == this) {
                cartItem.setCart(null);
            }
        }
    }



}

