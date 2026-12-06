package com.fooddelivery.order;

import com.fooddelivery.auth.User;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<FoodOrder, Long> {
    Optional<FoodOrder> findByIdempotencyKey(String key);
    Page<FoodOrder> findByCustomerOrderByCreatedAtDesc(User customer, Pageable pageable);
}
