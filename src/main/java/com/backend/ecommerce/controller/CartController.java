package com.backend.ecommerce.controller;

import com.backend.ecommerce.dto.request.AddCartItemRequest;
import com.backend.ecommerce.dto.request.UpdateCartItemRequest;
import com.backend.ecommerce.dto.response.CartResponse;
import com.backend.ecommerce.entity.Cart;
import com.backend.ecommerce.mapper.CartMapper;
import com.backend.ecommerce.service.CartService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cart")
public class CartController {

    private final CartService cartService;
    private final CartMapper cartMapper;

    public CartController(CartService cartService,
                          CartMapper cartMapper) {
        this.cartService = cartService;
        this.cartMapper = cartMapper;
    }

    @PostMapping("/items")
    public ResponseEntity<CartResponse> addItem(
            @RequestBody AddCartItemRequest request) {

        Cart cart = cartService.addItem(
                request.getUserId(),
                request.getProductId(),
                request.getQuantity());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(cartMapper.toResponse(cart));
    }

    @PutMapping("/items")
    public ResponseEntity<CartResponse> updateItem(
            @RequestBody UpdateCartItemRequest request) {

        Cart cart = cartService.updateItem(
                request.getUserId(),
                request.getProductId(),
                request.getQuantity());

        return ResponseEntity.ok(
                cartMapper.toResponse(cart));
    }

    @DeleteMapping("/{userId}/items/{productId}")
    public ResponseEntity<CartResponse> removeItem(
            @PathVariable Long userId,
            @PathVariable Long productId) {

        Cart cart = cartService.removeItem(
                userId,
                productId);

        return ResponseEntity.ok(
                cartMapper.toResponse(cart));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<CartResponse> getCart(
            @PathVariable Long userId) {

        Cart cart = cartService.getCart(userId);

        return ResponseEntity.ok(
                cartMapper.toResponse(cart));
    }

    @DeleteMapping("/{userId}/items")
    public ResponseEntity<Void> clearCart(
            @PathVariable Long userId) {

        cartService.clearCart(userId);

        return ResponseEntity.noContent().build();
    }
}