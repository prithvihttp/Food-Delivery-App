package com.fooddelivery.delivery;

import com.fooddelivery.auth.User;
import com.fooddelivery.auth.UserRepository;
import com.fooddelivery.auth.UserRole;
import com.fooddelivery.order.FoodOrder;
import com.fooddelivery.order.OrderRepository;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/delivery")
@PreAuthorize("hasRole('ADMIN')")
public class AdminDeliveryController {
    private final DeliveryService delivery;
    private final OrderRepository orders;
    private final UserRepository users;
    public AdminDeliveryController(DeliveryService delivery,OrderRepository orders,UserRepository users){
        this.delivery=delivery;this.orders=orders;this.users=users;
    }

    @PostMapping("/assignments")
    public DeliveryDtos.Response assign(@Valid @RequestBody DeliveryDtos.AssignRequest request){
        return delivery.assign(request.orderId(),request.partnerId());
    }

    @GetMapping("/partners")
    public List<PartnerResponse> partners(){
        return users.findAll().stream()
            .filter(user->user.getRole()==UserRole.DELIVERY_BOY&&user.isActive())
            .map(user->new PartnerResponse(user.getId(),user.getEmail()))
            .toList();
    }

    @GetMapping("/orders")
    public List<AdminOrderResponse> orders(){
        return orders.findAll().stream()
            .map(order->new AdminOrderResponse(order.getId(),order.getOrderNumber(),
                order.getStatus().name(),order.getCustomer().getEmail()))
            .toList();
    }

    @PostMapping("/orders/{orderId}/confirm")
    public AdminOrderResponse confirm(@PathVariable long orderId){
        FoodOrder order=orders.findById(orderId)
            .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
                org.springframework.http.HttpStatus.NOT_FOUND,"Order not found"));
        try{order.confirm();}catch(IllegalStateException exception){
            throw new org.springframework.web.server.ResponseStatusException(
                org.springframework.http.HttpStatus.BAD_REQUEST,exception.getMessage());
        }
        order=orders.save(order);
        return new AdminOrderResponse(order.getId(),order.getOrderNumber(),
            order.getStatus().name(),order.getCustomer().getEmail());
    }

    public record PartnerResponse(long id,String email){}
    public record AdminOrderResponse(long id,String orderNumber,String status,String customerEmail){}
}
