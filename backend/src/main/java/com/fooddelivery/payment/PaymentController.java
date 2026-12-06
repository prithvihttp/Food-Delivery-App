package com.fooddelivery.payment;

import com.fooddelivery.auth.*;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController{
    private final PaymentService payments;
    private final UserRepository users;
    public PaymentController(PaymentService payments,UserRepository users){this.payments=payments;this.users=users;}

    @PostMapping
    public PaymentDtos.Response create(Authentication authentication,@Valid @RequestBody PaymentDtos.CreateRequest request){
        return payments.create(current(authentication),request);
    }

    @PostMapping("/verify")
    public PaymentDtos.Response verify(Authentication authentication,@Valid @RequestBody PaymentDtos.VerifyRequest request){
        return payments.verify(current(authentication),request);
    }
    private User current(Authentication authentication){return users.findByEmailIgnoreCase(authentication.getName()).orElseThrow();}
}
