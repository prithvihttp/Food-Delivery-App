package com.fooddelivery.admin;

import com.fooddelivery.auth.UserRepository;
import com.fooddelivery.auth.UserRole;
import com.fooddelivery.food.FoodRepository;
import com.fooddelivery.order.FoodOrder;
import com.fooddelivery.order.OrderRepository;
import com.fooddelivery.order.OrderStatus;
import org.springframework.stereotype.Service;

@Service
public class AdminServiceImpl implements AdminService {
    private final OrderRepository orders;
    private final UserRepository users;
    private final FoodRepository foods;

    public AdminServiceImpl(OrderRepository orders, UserRepository users, FoodRepository foods) {
        this.orders = orders;
        this.users = users;
        this.foods = foods;
    }

    @Override
    public AdminDtos.Summary summary() {
        java.util.List<FoodOrder> all = orders.findAll();
        long revenue = all.stream().filter(order -> order.getStatus() == OrderStatus.DELIVERED)
                .mapToLong(order -> order.getTotal().movePointRight(2).longValueExact()).sum();
        long customers = users.findAll().stream().filter(user -> user.getRole() == UserRole.CUSTOMER).count();
        long partners = users.findAll().stream().filter(user -> user.getRole() == UserRole.DELIVERY_BOY && user.isActive()).count();
        long pending = all.stream().filter(order -> order.getStatus() != OrderStatus.DELIVERED && order.getStatus() != OrderStatus.CANCELLED).count();
        long completed = all.stream().filter(order -> order.getStatus() == OrderStatus.DELIVERED).count();
        long cancelled = all.stream().filter(order -> order.getStatus() == OrderStatus.CANCELLED).count();
        return new AdminDtos.Summary(revenue, all.size(), customers, foods.count(), partners, pending, completed, cancelled);
    }
}
