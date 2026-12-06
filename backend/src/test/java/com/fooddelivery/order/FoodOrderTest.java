package com.fooddelivery.order;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

class FoodOrderTest {
    @Test
    void acceptsValidLifecycleTransitions() {
        FoodOrder order = new FoodOrder(null, null, PaymentMethod.COD, "test-key",
                BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, null);
        order.transition(OrderStatus.CONFIRMED);
        order.transition(OrderStatus.PREPARING);
        order.transition(OrderStatus.READY_FOR_PICKUP);
        order.transition(OrderStatus.ASSIGNED);
        assertEquals(OrderStatus.ASSIGNED, order.getStatus());
    }

    @Test
    void rejectsDeliveredCancellation() {
        FoodOrder order = new FoodOrder(null, null, PaymentMethod.COD, "test-key",
                BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, null);
        order.transition(OrderStatus.CONFIRMED);
        order.transition(OrderStatus.PREPARING);
        order.transition(OrderStatus.READY_FOR_PICKUP);
        order.transition(OrderStatus.ASSIGNED);
        order.transition(OrderStatus.ACCEPTED);
        order.transition(OrderStatus.PICKED_UP);
        order.transition(OrderStatus.OUT_FOR_DELIVERY);
        order.transition(OrderStatus.DELIVERED);
        assertThrows(IllegalStateException.class, order::cancel);
    }
}
