package com.backend.ecommerce.entity;

import com.backend.ecommerce.entity.enums.OrderStatus;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    // used list because I'll be working with JPA/Hibernate later
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> orderItems = new ArrayList<>();

    private BigDecimal totalAmount;
    private OrderStatus orderStatus;


    public Order(User user,
                 BigDecimal totalAmount,
                 OrderStatus orderStatus) {


        this.user = user;
        this.totalAmount = totalAmount;
        this.orderStatus = orderStatus;

        for (OrderItem item : orderItems) {
            addOrderItem(item);
        }
    }

    public Order() {

    }

    public Long getId() {
        return id;
    }

    

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public List<OrderItem> getOrderItems() {
        return Collections.unmodifiableList(orderItems);
    }



    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public OrderStatus getOrderStatus() {
        return orderStatus;
    }


    @Override
    public String toString() {
        return "Order{" +
                "id=" + id +
                ", user=" + user.getId() +
                ", orderItems=" + orderItems.size() +
                ", totalAmount=" + totalAmount +
                ", orderStatus=" + orderStatus +
                '}';
    }

    public BigDecimal calculateTotal() {
        BigDecimal total = BigDecimal.ZERO;

        for (OrderItem currentItem : orderItems) {
            total = total.add(currentItem.getPrice().multiply(BigDecimal.valueOf(currentItem.getQuantity())));
        }

        return total;
    }

    public void updateStatus(OrderStatus newStatus) {

        // invalid null input check
        if(newStatus == null) {
            throw new IllegalArgumentException("New Status must not be null");
        }

        if(orderStatus == OrderStatus.CANCELLED) {
            throw new IllegalArgumentException("Cannot move to a new state. The order is CANCELLED");
        }

        if(orderStatus == OrderStatus.DELIVERED) {
            throw new IllegalArgumentException("Cannot move to a new state. The order is already DELIVERED");
        }

        validateStatusTransition(orderStatus, newStatus);

        orderStatus = newStatus;

        if(orderStatus == OrderStatus.CANCELLED) {
            for(OrderItem orderItem : orderItems) {
                orderItem.getProduct().increaseStock(orderItem.getQuantity());
            }
        }
    }

    public void validateStatusTransition(OrderStatus current, OrderStatus next) {

        if (current == next) return;

        boolean isValid = switch (current) {
            case PENDING -> (next == OrderStatus.CONFIRMED || next == OrderStatus.CANCELLED);
            case CONFIRMED -> (next == OrderStatus.SHIPPED || next == OrderStatus.CANCELLED);
            case SHIPPED -> (next == OrderStatus.DELIVERED);
            case DELIVERED, CANCELLED -> false;
        };

        if (!isValid) {
            throw new IllegalStateException(
                    String.format("Invalid order status transition from %s to %s", current, next)
            );
        }
    }

    public void addOrderItem(OrderItem orderItem) {
        orderItems.add(orderItem);
        orderItem.setOrder(this);
    }

    public void removeOrderItem(OrderItem orderItem) {
        orderItems.remove(orderItem);
        orderItem.setOrder(null);
    }
}
