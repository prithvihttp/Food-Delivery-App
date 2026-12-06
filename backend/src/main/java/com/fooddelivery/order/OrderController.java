package com.fooddelivery.order;

import com.fooddelivery.auth.User;
import com.fooddelivery.auth.UserRepository;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {
    private final OrderService orders;
    private final UserRepository users;

    public OrderController(OrderService orders, UserRepository users) {
        this.orders=orders; this.users=users;
    }

    @PostMapping
    public OrderDtos.Response create(Authentication authentication,
                                     @Valid @RequestBody OrderDtos.CreateRequest request) {
        return orders.create(currentUser(authentication),request);
    }

    @GetMapping
    public Page<OrderDtos.Response> history(Authentication authentication,
                                            @RequestParam(defaultValue="0") int page,
                                            @RequestParam(defaultValue="10") int size) {
        return orders.history(currentUser(authentication),page,size);
    }

    @PostMapping("/{orderId}/cancel")
    public OrderDtos.Response cancel(Authentication authentication,@PathVariable long orderId){
        return orders.cancel(currentUser(authentication),orderId);
    }

    @PatchMapping("/{orderId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public OrderDtos.Response status(@PathVariable long orderId,
                                     @Valid @RequestBody OrderDtos.StatusRequest request){
        return orders.updateStatus(orderId,request.status());
    }

    private User currentUser(Authentication authentication){
        return users.findByEmailIgnoreCase(authentication.getName()).orElseThrow();
    }
}
