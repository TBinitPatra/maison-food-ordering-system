package com.example.foodordering.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.foodordering.model.FoodOrder;

public interface FoodOrderRepository extends JpaRepository<FoodOrder, Long> {

    List<FoodOrder> findByCustomerIdOrderByOrderedAtDesc(Long customerId);

    List<FoodOrder> findAllByOrderByOrderedAtDesc();
}
