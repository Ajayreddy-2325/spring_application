package com.myshop.shop.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.myshop.shop.modelling.Product;

public interface repository extends JpaRepository<Product, Long>,JpaSpecificationExecutor<Product> {
    List<Product> findByNameContainingIgnoreCase(String name);
    List<Product> findByPriceBetween(double minPrice, double maxPrice);
}
