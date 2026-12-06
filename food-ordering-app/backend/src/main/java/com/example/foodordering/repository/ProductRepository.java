package com.example.foodordering.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.foodordering.model.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {
}
