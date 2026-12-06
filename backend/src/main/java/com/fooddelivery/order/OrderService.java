package com.fooddelivery.order;

import com.fooddelivery.auth.User;
import org.springframework.data.domain.Page;

public interface OrderService {
    OrderDtos.Response create(User user, OrderDtos.CreateRequest request);
    Page<OrderDtos.Response> history(User user, int page, int size);
    OrderDtos.Response cancel(User user, long orderId);
    OrderDtos.Response updateStatus(long orderId, OrderStatus status);
}
