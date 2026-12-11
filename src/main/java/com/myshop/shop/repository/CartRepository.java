package com.myshop.shop.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.myshop.shop.modelling.Cart;

public interface CartRepository extends JpaRepository<Cart, Long> {
    // Additional query methods can be defined here if needed
    Optional<Cart> findByUserId(Long userId);
}
