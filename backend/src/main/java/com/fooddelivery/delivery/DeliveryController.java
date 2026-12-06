package com.fooddelivery.delivery;

import com.fooddelivery.auth.*;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/delivery")
public class DeliveryController {
    private final DeliveryService delivery;
    private final UserRepository users;

    public DeliveryController(DeliveryService delivery,UserRepository users){
        this.delivery=delivery;this.users=users;
    }
    @GetMapping("/assignments")
    @PreAuthorize("hasRole('DELIVERY_BOY')")
    public List<DeliveryDtos.Response> mine(Authentication authentication){
        return delivery.mine(current(authentication));
    }
    @GetMapping("/available")
    @PreAuthorize("hasRole('DELIVERY_BOY')")
    public List<DeliveryDtos.Response> available(){return delivery.available();}
    @PostMapping("/assignments/{id}/accept")
    @PreAuthorize("hasRole('DELIVERY_BOY')")
    public DeliveryDtos.Response accept(Authentication authentication,@PathVariable long id){
        return delivery.accept(current(authentication),id);
    }
    @PostMapping("/assignments/{id}/reject")
    @PreAuthorize("hasRole('DELIVERY_BOY')")
    public DeliveryDtos.Response reject(Authentication authentication,@PathVariable long id){
        return delivery.reject(current(authentication),id);
    }
    @PatchMapping("/assignments/{id}/status")
    @PreAuthorize("hasRole('DELIVERY_BOY')")
    public DeliveryDtos.Response status(Authentication authentication,@PathVariable long id,
                                        @Valid @RequestBody DeliveryDtos.StatusRequest request){
        return delivery.updateStatus(current(authentication),id,request.status());
    }
    private User current(Authentication authentication){
        return users.findByEmailIgnoreCase(authentication.getName()).orElseThrow();
    }
}
