package com.backend.ecommerce.initalizer;

import com.backend.ecommerce.entity.Cart;
import com.backend.ecommerce.entity.Category;
import com.backend.ecommerce.entity.Product;
import com.backend.ecommerce.entity.User;
import com.backend.ecommerce.repository.CartRepository;
import com.backend.ecommerce.repository.CategoryRepository;
import com.backend.ecommerce.repository.ProductRepository;
import com.backend.ecommerce.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

@Configuration
public class DevelopmentDataInitializer {

    @Bean
    CommandLineRunner initData(
            CategoryRepository categoryRepository,
            ProductRepository productRepository,
            UserRepository userRepository,
            CartRepository cartRepository
    ) {

        return args -> {

            Category electronics = new Category("Electronics");
            Category fashion = new Category("Fashion");

            categoryRepository.save(electronics);
            categoryRepository.save(fashion);


            Product laptop =
                    new Product(
                            "Laptop",
                            new BigDecimal("80000"),
                            10,
                            electronics);

            Product mouse =
                    new Product(
                            "Mouse",
                            new BigDecimal("1200"),
                            25,
                            electronics);

            Product backpack =
                    new Product(
                            "Backpack",
                            new BigDecimal("2500"),
                            5,
                            fashion);

            productRepository.save(laptop);
            productRepository.save(mouse);
            productRepository.save(backpack);


            User user = new User(
                    "Saurabh",
                    "saurabh@example.com"
            );

            userRepository.save(user);

            Cart cart = new Cart(user);

            user.setCart(cart);

            cartRepository.save(cart);

        };
    }
}