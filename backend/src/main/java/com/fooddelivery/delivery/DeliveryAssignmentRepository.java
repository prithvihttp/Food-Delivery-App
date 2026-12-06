package com.fooddelivery.delivery;

import com.fooddelivery.auth.User;
import com.fooddelivery.order.FoodOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface DeliveryAssignmentRepository extends JpaRepository<DeliveryAssignment,Long>{
    Optional<DeliveryAssignment> findByOrder(FoodOrder order);
    List<DeliveryAssignment> findByPartnerOrderByAssignedAtDesc(User partner);
    List<DeliveryAssignment> findByStatus(DeliveryStatus status);
}
