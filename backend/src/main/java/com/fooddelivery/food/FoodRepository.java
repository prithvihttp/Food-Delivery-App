package com.fooddelivery.food;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FoodRepository extends JpaRepository<Food, Long> {
    Page<Food> findByAvailableTrueAndNameContainingIgnoreCase(String query, Pageable pageable);
    Page<Food> findByAvailableTrue(Pageable pageable);
}
