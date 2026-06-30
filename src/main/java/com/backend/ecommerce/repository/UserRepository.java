package com.backend.ecommerce.repository;

import com.backend.ecommerce.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}
